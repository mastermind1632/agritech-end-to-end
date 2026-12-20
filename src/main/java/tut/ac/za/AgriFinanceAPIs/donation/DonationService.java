package tut.ac.za.AgriFinanceAPIs.donation;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import tut.ac.za.AgriFinanceAPIs.common.AuditService;
import tut.ac.za.AgriFinanceAPIs.donation.DonationDtos.*;
import tut.ac.za.AgriFinanceAPIs.farmer.Farmer;
import tut.ac.za.AgriFinanceAPIs.farmer.FarmerRepository;
import tut.ac.za.AgriFinanceAPIs.marketplace.ListingRepository;
import tut.ac.za.AgriFinanceAPIs.marketplace.ListingRequest;
import tut.ac.za.AgriFinanceAPIs.marketplace.ListingResponse;
import tut.ac.za.AgriFinanceAPIs.marketplace.ListingService;
import tut.ac.za.AgriFinanceAPIs.notification.NotificationHub;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Community donations: farmers offer surplus produce, verified organisations nearby are told and one of them
 * collects it; organisations also post pooled drives that farmers pledge towards. Every completed donation becomes a
 * record that receipts are produced from. Same conventions as the rest of the platform: the acting user always comes
 * from the login token, rows that compete for the same thing are locked, and people are told in plain words.
 */
@Service
public class DonationService {

    private static final String LINK = "donations";
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH);
    private static final BigDecimal MAX_QUANTITY = new BigDecimal("1000000");

    private final DonationOrganisationRepository orgs;
    private final SurplusOfferRepository offers;
    private final DonationPoolRepository pools;
    private final PoolPledgeRepository pledges;
    private final DonationRecordRepository records;
    private final FarmerRepository farmers;
    private final ListingRepository listings;
    private final ListingService listingService;
    private final NotificationHub notifications;
    private final AuditService audit;

    public DonationService(DonationOrganisationRepository orgs, SurplusOfferRepository offers,
                           DonationPoolRepository pools, PoolPledgeRepository pledges,
                           DonationRecordRepository records, FarmerRepository farmers,
                           ListingRepository listings, ListingService listingService,
                           NotificationHub notifications, AuditService audit) {
        this.orgs = orgs;
        this.offers = offers;
        this.pools = pools;
        this.pledges = pledges;
        this.records = records;
        this.farmers = farmers;
        this.listings = listings;
        this.listingService = listingService;
        this.notifications = notifications;
        this.audit = audit;
    }

    // ================================================================ organisations

    @Transactional(readOnly = true)
    public OrganisationView myOrganisation(String userId) {
        return orgs.findById(userId).map(o -> orgView(o, farmers.findById(userId).orElse(null), true)).orElse(null);
    }

    @Transactional
    public OrganisationView saveOrganisation(String userId, OrganisationRequest r) {
        if (r == null) throw bad("Please fill in your organisation's details");
        String type = r.orgType() == null || r.orgType().isBlank() ? "OTHER" : r.orgType().trim().toUpperCase();
        if (!DonationRules.ORG_TYPES.contains(type)) throw bad("Choose what kind of organisation you are");
        String registration = blankToNull(r.registrationNumber());
        if (registration == null) throw bad("Please enter your registration number so we can approve your organisation");
        String pbo = blankToNull(r.pboNumber());
        String town = blankToNull(r.location());
        if (town == null) throw bad("Please tell us the town or area you are in, so farmers near you can reach you");
        if (registration.length() > 40 || (pbo != null && pbo.length() > 40)) throw bad("A registration number is too long (max 40 characters)");
        if (town.length() > 150) throw bad("The town or area is too long (max 150 characters)");
        if (r.address() != null && r.address().length() > 200) throw bad("The address is too long (max 200 characters)");
        if (r.about() != null && r.about().length() > 500) throw bad("The description is too long (max 500 characters)");
        checkCoordinates(r.latitude(), r.longitude());
        int radius = r.serviceRadiusKm() == null ? DonationRules.DEFAULT_RADIUS_KM : r.serviceRadiusKm();
        if (radius < 1 || radius > DonationRules.MAX_RADIUS_KM) throw bad("How far you can travel must be between 1 and " + DonationRules.MAX_RADIUS_KM + " km");

        Farmer account = farmers.findById(userId).orElseThrow(() -> notFound("Account not found"));
        DonationOrganisation o = orgs.findById(userId).orElse(null);
        boolean isNew = o == null;
        boolean identityChanged = !isNew && (!Objects.equals(o.getRegistrationNumber(), registration) || !Objects.equals(o.getPboNumber(), pbo));
        if (isNew) {
            o = new DonationOrganisation();
            o.setFarmerId(userId);
        }
        o.setOrgType(type);
        o.setRegistrationNumber(registration);
        o.setPboNumber(pbo);
        o.setAddress(blankToNull(r.address()));
        o.setLocation(town);
        o.setLatitude(r.latitude());
        o.setLongitude(r.longitude());
        o.setServiceRadiusKm(radius);
        o.setAbout(blankToNull(r.about()));
        if (identityChanged && o.isVerified()) {
            // New registration numbers must be checked again before the organisation is told about more produce.
            o.setVerified(false);
            o.setVerifiedAt(null);
            o.setVerifiedBy(null);
        }
        DonationOrganisation saved = orgs.save(o);
        if (isNew || identityChanged) {
            notifications.notifyAdmins("DONATION", "Organisation waiting for approval: " + account.getName(),
                    "Check the registration number before approving, so only real organisations receive produce.", "admin");
            audit.record(userId, isNew ? "DONATION_ORG_REGISTERED" : "DONATION_ORG_CHANGED", "DONATION_ORG", userId, registration);
        }
        return orgView(saved, account, true);
    }

    /** All organisations for the administrator, those waiting for approval first. */
    @Transactional(readOnly = true)
    public List<OrganisationView> organisations() {
        List<DonationOrganisation> all = orgs.findAllByOrderByCreatedAtDesc();
        Map<String, Farmer> accounts = accounts(all.stream().map(DonationOrganisation::getFarmerId).collect(Collectors.toSet()));
        return all.stream()
                .sorted(Comparator.comparing(DonationOrganisation::isVerified))
                .map(o -> orgView(o, accounts.get(o.getFarmerId()), true)).toList();
    }

    @Transactional
    public OrganisationView decide(String orgId, Decision d, String adminId) {
        DonationOrganisation o = orgs.findById(orgId).orElseThrow(() -> notFound("Organisation not found"));
        boolean approve = d != null && d.approve();
        o.setVerified(approve);
        o.setVerifiedAt(approve ? LocalDateTime.now() : null);
        o.setVerifiedBy(approve ? adminId : null);
        DonationOrganisation saved = orgs.save(o);
        if (approve) {
            tell(orgId, "Your organisation is approved",
                    "You will now be told when farmers near you have fresh produce to give away, and you can post drives for farmers to pledge to.");
        } else {
            String note = d == null ? null : blankToNull(d.note());
            tell(orgId, "We could not approve your organisation yet",
                    note != null ? note : "Please check your registration number and details, then save them again.");
        }
        audit.record(adminId, approve ? "DONATION_ORG_APPROVED" : "DONATION_ORG_REJECTED", "DONATION_ORG", orgId, null);
        return orgView(saved, farmers.findById(orgId).orElse(null), true);
    }

    // ================================================================ surplus offers (farmer side)

    /** Shows the farmer their choices (donate, discounted sale, keep) before anything is posted. */
    @Transactional(readOnly = true)
    public OptionsView preview(OfferRequest r) {
        validateOffer(r);
        long days = daysLeft(r.collectBy());
        List<DonationOrganisation> near = nearbyOrganisations(r.latitude(), r.longitude(), r.location());
        int withReceipts = (int) near.stream().filter(o -> o.getPboNumber() != null).count();
        BigDecimal market = null;
        String marketUnit = null;
        for (Object[] row : listings.askingPrices("%" + r.product().trim().toLowerCase() + "%")) {
            if (r.unit().trim().equalsIgnoreCase(String.valueOf(row[0])) && row[1] != null) {
                market = BigDecimal.valueOf(((Number) row[1]).doubleValue()).setScale(2, RoundingMode.HALF_UP);
                marketUnit = String.valueOf(row[0]);
                break;
            }
        }
        return new OptionsView(days, near.size(), withReceipts, market, marketUnit,
                DonationRules.options(r.quantity(), r.valuePerUnit(), days, near.size(), withReceipts));
    }

    @Transactional
    public OfferView create(String farmerId, OfferRequest r) {
        validateOffer(r);
        SurplusOffer o = new SurplusOffer();
        o.setFarmerId(farmerId);
        o.setProduct(r.product().trim());
        o.setCategory(blankToNull(r.category()));
        o.setUnit(r.unit().trim().toLowerCase());
        o.setQuantity(r.quantity());
        o.setValuePerUnit(r.valuePerUnit());
        o.setCollectBy(r.collectBy());
        o.setLocation(blankToNull(r.location()));
        o.setLatitude(r.latitude());
        o.setLongitude(r.longitude());
        o.setPickupDetails(blankToNull(r.pickupDetails()));
        o.setConditionNote(blankToNull(r.conditionNote()));
        SurplusOffer saved = offers.save(o);
        notifyNearby(saved, null);
        audit.record(farmerId, "DONATION_OFFER_CREATED", "DONATION_OFFER", String.valueOf(saved.getId()), saved.getProduct());
        return offerViews(List.of(saved), farmerId, null).get(0);
    }

    @Transactional(readOnly = true)
    public List<OfferView> mine(String farmerId) {
        return offerViews(offers.findByFarmerIdOrderByCreatedAtDesc(farmerId), farmerId, null);
    }

    @Transactional
    public OfferView cancel(String farmerId, Long id) {
        SurplusOffer o = offers.findForUpdate(id).orElseThrow(() -> notFound("Offer not found"));
        requireOwner(o, farmerId);
        if (!"OPEN".equals(o.getStatus()) && !"CLAIMED".equals(o.getStatus())) throw conflict("This offer can no longer be cancelled.");
        String claimer = o.getClaimedBy();
        o.setStatus("CANCELLED");
        offers.save(o);
        if (claimer != null) {
            tell(claimer, "A donation was cancelled", "The farmer cancelled the " + o.getProduct() + " you were going to collect.");
        }
        return offerViews(List.of(o), farmerId, null).get(0);
    }

    /** Moves an offer that nobody has claimed yet to the Farm Market at a discount. */
    @Transactional
    public OfferView switchToSale(String farmerId, Long id, SellAtDiscount body) {
        SurplusOffer o = offers.findForUpdate(id).orElseThrow(() -> notFound("Offer not found"));
        requireOwner(o, farmerId);
        if ("CLAIMED".equals(o.getStatus())) throw conflict("An organisation has already said it will collect this. Cancel the offer first if you would rather sell it.");
        if (!"OPEN".equals(o.getStatus())) throw conflict("This offer is no longer open.");
        long days = daysLeft(o.getCollectBy());
        BigDecimal price = priceOrSuggestion(body, o.getValuePerUnit(), days);
        ListingResponse listing = createDiscountListing(farmerId, o.getProduct(), o.getCategory(), o.getUnit(), o.getQuantity(), price,
                o.getCollectBy(), o.getLocation(), o.getLatitude(), o.getLongitude());
        o.setStatus("SOLD");
        o.setListingId(listing.id());
        offers.save(o);
        audit.record(farmerId, "DONATION_OFFER_TO_SALE", "DONATION_OFFER", String.valueOf(id), "listing " + listing.id());
        return offerViews(List.of(o), farmerId, null).get(0);
    }

    /** The "sell it cheaper" choice taken straight from the options screen, without posting an offer first. */
    @Transactional
    public SaleResult sellAtDiscount(String farmerId, OfferRequest r, SellAtDiscount body) {
        validateOffer(r);
        long days = daysLeft(r.collectBy());
        BigDecimal price = priceOrSuggestion(body, r.valuePerUnit(), days);
        ListingResponse l = createDiscountListing(farmerId, r.product().trim(), blankToNull(r.category()), r.unit().trim().toLowerCase(),
                r.quantity(), price, r.collectBy(), blankToNull(r.location()), r.latitude(), r.longitude());
        return new SaleResult(l.id(), r.product().trim(), r.unit().trim().toLowerCase(), price, r.quantity(),
                DonationRules.total(r.quantity(), price));
    }

    // ================================================================ surplus offers (organisation side)

    /** Open offers an approved organisation can collect. Only those within reach unless everything is asked for. */
    @Transactional(readOnly = true)
    public List<OfferView> nearbyOffers(String orgId, boolean everything) {
        DonationOrganisation org = requireVerified(orgId);
        LocalDate today = LocalDate.now();
        List<SurplusOffer> open = offers.findByStatusOrderByCollectByAsc("OPEN").stream()
                .filter(o -> !o.getCollectBy().isBefore(today))
                .filter(o -> everything || DonationRules.nearby(org.getLatitude(), org.getLongitude(), org.getServiceRadiusKm(),
                        org.getLocation(), o.getLatitude(), o.getLongitude(), o.getLocation()))
                .toList();
        return offerViews(open, orgId, org);
    }

    @Transactional(readOnly = true)
    public List<OfferView> claimed(String orgId) {
        DonationOrganisation org = orgs.findById(orgId).orElse(null);
        return offerViews(offers.findByClaimedByOrderByCreatedAtDesc(orgId), orgId, org);
    }

    @Transactional
    public OfferView claim(String orgId, Long id) {
        DonationOrganisation org = requireVerified(orgId);
        SurplusOffer o = offers.findForUpdate(id).orElseThrow(() -> notFound("Offer not found"));
        if (!"OPEN".equals(o.getStatus())) throw conflict("Someone else has already offered to collect this, or it is no longer available.");
        if (o.getCollectBy().isBefore(LocalDate.now())) throw conflict("The last day to collect this has passed.");
        o.setStatus("CLAIMED");
        o.setClaimedBy(orgId);
        o.setClaimedAt(LocalDateTime.now());
        offers.save(o);
        String name = farmers.findById(orgId).map(Farmer::getName).orElse("An organisation");
        tell(o.getFarmerId(), name + " will collect your " + o.getProduct(),
                "Please keep it ready by " + o.getCollectBy().format(DAY) + ". They will be in touch on your phone number.");
        audit.record(orgId, "DONATION_OFFER_CLAIMED", "DONATION_OFFER", String.valueOf(id), null);
        return offerViews(List.of(o), orgId, org).get(0);
    }

    /** The organisation cannot make it after all: the offer goes back out to everyone nearby. */
    @Transactional
    public OfferView release(String orgId, Long id) {
        SurplusOffer o = offers.findForUpdate(id).orElseThrow(() -> notFound("Offer not found"));
        if (!orgId.equals(o.getClaimedBy()) || !"CLAIMED".equals(o.getStatus())) throw conflict("You are not collecting this one.");
        String name = farmers.findById(orgId).map(Farmer::getName).orElse("The organisation");
        o.setStatus("OPEN");
        o.setClaimedBy(null);
        o.setClaimedAt(null);
        offers.save(o);
        tell(o.getFarmerId(), name + " can no longer collect your " + o.getProduct(),
                "Your offer is open again and organisations near you have been told.");
        notifyNearby(o, orgId);
        return offerViews(List.of(o), orgId, orgs.findById(orgId).orElse(null)).get(0);
    }

    /** The organisation confirms what it actually received; this creates the donation record and receipt. */
    @Transactional
    public OfferView received(String orgId, Long id, Received body) {
        SurplusOffer o = offers.findForUpdate(id).orElseThrow(() -> notFound("Offer not found"));
        if (!orgId.equals(o.getClaimedBy()) || !"CLAIMED".equals(o.getStatus())) throw conflict("You are not collecting this one.");
        BigDecimal qty = body == null || body.quantity() == null ? o.getQuantity() : body.quantity();
        if (qty.signum() <= 0) throw bad("Please enter how much you received");
        if (qty.compareTo(o.getQuantity()) > 0) throw bad("You cannot receive more than the farmer offered (" + fmt(o.getQuantity(), o.getUnit()) + ")");
        o.setStatus("COLLECTED");
        o.setReceivedAt(LocalDateTime.now());
        offers.save(o);
        DonationRecord rec = record("OFFER", o.getId(), null, o.getFarmerId(), orgId, o.getProduct(), o.getUnit(), qty, o.getValuePerUnit());
        String name = farmers.findById(orgId).map(Farmer::getName).orElse("The organisation");
        tell(o.getFarmerId(), "Thank you! " + name + " received your " + o.getProduct(),
                fmt(qty, o.getUnit()) + " donated. Your receipt " + rec.getReceiptNumber() + " is ready.");
        audit.record(orgId, "DONATION_RECEIVED", "DONATION_RECORD", String.valueOf(rec.getId()), rec.getReceiptNumber());
        return offerViews(List.of(o), orgId, orgs.findById(orgId).orElse(null)).get(0);
    }

    // ================================================================ pooled drives

    @Transactional
    public PoolView createPool(String orgId, PoolRequest r) {
        requireVerified(orgId);
        if (r == null) throw bad("Please fill in the details of your drive");
        if (r.title() == null || r.title().isBlank()) throw bad("Give your drive a short title");
        if (r.title().trim().length() > 150) throw bad("The title is too long (max 150 characters)");
        if (r.product() == null || r.product().isBlank()) throw bad("Say what you need, for example maize meal");
        if (r.product().trim().length() > 100) throw bad("The product name is too long (max 100 characters)");
        if (r.unit() == null || !DonationRules.UNITS.contains(r.unit().trim().toLowerCase())) throw bad("Unit must be one of: " + String.join(", ", new TreeSet<>(DonationRules.UNITS)));
        if (r.targetQuantity() == null || r.targetQuantity().signum() <= 0 || r.targetQuantity().compareTo(MAX_QUANTITY) > 0) throw bad("How much you need must be more than zero");
        if (r.description() != null && r.description().length() > 500) throw bad("The description is too long (max 500 characters)");
        if (r.deadline() != null && r.deadline().isBefore(LocalDate.now())) throw bad("The last day to give cannot be in the past");
        DonationPool p = new DonationPool();
        p.setOrganisationId(orgId);
        p.setTitle(r.title().trim());
        p.setProduct(r.product().trim());
        p.setUnit(r.unit().trim().toLowerCase());
        p.setTargetQuantity(r.targetQuantity());
        p.setDescription(blankToNull(r.description()));
        p.setDeadline(r.deadline());
        DonationPool saved = pools.save(p);
        audit.record(orgId, "DONATION_POOL_CREATED", "DONATION_POOL", String.valueOf(saved.getId()), saved.getTitle());
        return poolViews(List.of(saved), orgId).get(0);
    }

    /** status: open (default), filled, closed or expired. */
    @Transactional(readOnly = true)
    public List<PoolView> listPools(String status, String viewerId) {
        String s = status == null || status.isBlank() ? "OPEN" : status.trim().toUpperCase();
        if (!Set.of("OPEN", "FILLED", "CLOSED", "EXPIRED").contains(s)) throw bad("Status must be open, filled, closed or expired");
        return poolViews(pools.findByStatusOrderByDeadlineAscCreatedAtDesc(s), viewerId);
    }

    @Transactional(readOnly = true)
    public List<PoolView> minePools(String orgId) {
        return poolViews(pools.findByOrganisationIdOrderByCreatedAtDesc(orgId), orgId);
    }

    @Transactional
    public PoolView closePool(String orgId, Long poolId) {
        DonationPool p = pools.findForUpdate(poolId).orElseThrow(() -> notFound("Drive not found"));
        requirePoolOwner(p, orgId);
        if (!"OPEN".equals(p.getStatus()) && !"FILLED".equals(p.getStatus())) throw conflict("This drive is already finished.");
        p.setStatus("CLOSED");
        pools.save(p);
        for (PoolPledge pl : pledges.findByPoolIdOrderByCreatedAtAsc(poolId)) {
            if ("PLEDGED".equals(pl.getStatus())) {
                tell(pl.getFarmerId(), "The drive \"" + p.getTitle() + "\" was closed",
                        "Please contact the organisation before you deliver your pledge of " + fmt(pl.getQuantity(), p.getUnit()) + ".");
            }
        }
        return poolViews(List.of(p), orgId).get(0);
    }

    @Transactional
    public PledgeView pledge(String farmerId, Long poolId, PledgeRequest r) {
        DonationPool p = pools.findForUpdate(poolId).orElseThrow(() -> notFound("Drive not found"));
        if (r == null || r.quantity() == null || r.quantity().signum() <= 0) throw bad("Please enter how much you can give");
        if (r.valuePerUnit() != null && r.valuePerUnit().signum() < 0) throw bad("The value per unit cannot be negative");
        if (!"OPEN".equals(p.getStatus())) throw conflict("This drive is not taking pledges any more.");
        if (p.getDeadline() != null && p.getDeadline().isBefore(LocalDate.now())) throw conflict("The last day to give for this drive has passed.");
        BigDecimal remaining = p.getTargetQuantity().subtract(p.getPledgedQuantity());
        if (r.quantity().compareTo(remaining) > 0) {
            throw bad("Only " + fmt(remaining, p.getUnit()) + " is still needed. Please pledge that much or less.");
        }
        PoolPledge pl = new PoolPledge();
        pl.setPoolId(poolId);
        pl.setFarmerId(farmerId);
        pl.setQuantity(r.quantity());
        pl.setValuePerUnit(r.valuePerUnit() == null ? BigDecimal.ZERO : r.valuePerUnit());
        PoolPledge saved = pledges.save(pl);
        p.setPledgedQuantity(p.getPledgedQuantity().add(r.quantity()));
        boolean filled = p.getPledgedQuantity().compareTo(p.getTargetQuantity()) >= 0;
        if (filled) p.setStatus("FILLED");
        pools.save(p);
        String farmer = farmers.findById(farmerId).map(Farmer::getName).orElse("A farmer");
        tell(p.getOrganisationId(), farmer + " pledged " + fmt(r.quantity(), p.getUnit()) + " to \"" + p.getTitle() + "\"",
                filled ? "Your drive is full. Everyone has pledged what you asked for." : fmt(p.getTargetQuantity().subtract(p.getPledgedQuantity()), p.getUnit()) + " still needed.");
        audit.record(farmerId, "DONATION_PLEDGED", "DONATION_POOL", String.valueOf(poolId), r.quantity().toPlainString());
        return pledgeViews(List.of(saved), farmerId).get(0);
    }

    @Transactional
    public PledgeView cancelPledge(String farmerId, Long pledgeId) {
        PoolPledge pl = pledges.findById(pledgeId).orElseThrow(() -> notFound("Pledge not found"));
        if (!pl.getFarmerId().equals(farmerId)) throw forbidden("You can only change your own pledges");
        DonationPool p = pools.findForUpdate(pl.getPoolId()).orElseThrow(() -> notFound("Drive not found"));
        if (!"PLEDGED".equals(pl.getStatus())) throw conflict("This pledge can no longer be cancelled.");
        pl.setStatus("CANCELLED");
        pledges.save(pl);
        p.setPledgedQuantity(p.getPledgedQuantity().subtract(pl.getQuantity()).max(BigDecimal.ZERO));
        if ("FILLED".equals(p.getStatus()) && (p.getDeadline() == null || !p.getDeadline().isBefore(LocalDate.now()))) p.setStatus("OPEN");
        pools.save(p);
        tell(p.getOrganisationId(), "A pledge to \"" + p.getTitle() + "\" was cancelled",
                fmt(pl.getQuantity(), p.getUnit()) + " is needed again.");
        return pledgeViews(List.of(pl), farmerId).get(0);
    }

    @Transactional(readOnly = true)
    public List<PledgeView> myPledges(String farmerId) {
        return pledgeViews(pledges.findByFarmerIdOrderByCreatedAtDesc(farmerId), farmerId);
    }

    @Transactional(readOnly = true)
    public List<PledgeView> poolPledges(String orgId, Long poolId) {
        DonationPool p = pools.findById(poolId).orElseThrow(() -> notFound("Drive not found"));
        requirePoolOwner(p, orgId);
        return pledgeViews(pledges.findByPoolIdOrderByCreatedAtAsc(poolId), orgId);
    }

    /** The organisation confirms the pledged produce arrived; this creates the donation record and receipt. */
    @Transactional
    public PledgeView pledgeReceived(String orgId, Long pledgeId) {
        PoolPledge pl = pledges.findById(pledgeId).orElseThrow(() -> notFound("Pledge not found"));
        DonationPool p = pools.findForUpdate(pl.getPoolId()).orElseThrow(() -> notFound("Drive not found"));
        requirePoolOwner(p, orgId);
        if (!"PLEDGED".equals(pl.getStatus())) throw conflict("This pledge has already been dealt with.");
        pl.setStatus("RECEIVED");
        pl.setReceivedAt(LocalDateTime.now());
        pledges.save(pl);
        DonationRecord rec = record("POOL", null, pl.getId(), pl.getFarmerId(), orgId, p.getProduct(), p.getUnit(), pl.getQuantity(), pl.getValuePerUnit());
        String name = farmers.findById(orgId).map(Farmer::getName).orElse("The organisation");
        tell(pl.getFarmerId(), "Thank you! " + name + " received your pledge",
                fmt(pl.getQuantity(), p.getUnit()) + " of " + p.getProduct() + " donated. Your receipt " + rec.getReceiptNumber() + " is ready.");
        audit.record(orgId, "DONATION_RECEIVED", "DONATION_RECORD", String.valueOf(rec.getId()), rec.getReceiptNumber());
        return pledgeViews(List.of(pl), orgId).get(0);
    }

    // ================================================================ records and receipts

    @Transactional(readOnly = true)
    public List<RecordView> records(String userId, boolean organisation) {
        List<DonationRecord> list = organisation
                ? records.findByOrganisationIdOrderByDonatedOnDescIdDesc(userId)
                : records.findByFarmerIdOrderByDonatedOnDescIdDesc(userId);
        return recordViews(list);
    }

    @Transactional(readOnly = true)
    public RecordView receipt(Long id, String userId, boolean admin) {
        DonationRecord r = records.findById(id).orElseThrow(() -> notFound("Receipt not found"));
        if (!admin && !r.getFarmerId().equals(userId) && !r.getOrganisationId().equals(userId)) {
            throw forbidden("You can only see your own receipts");
        }
        return recordViews(List.of(r)).get(0);
    }

    @Transactional(readOnly = true)
    public Summary summary(String userId, boolean organisation) {
        List<DonationRecord> list = organisation
                ? records.findByOrganisationIdOrderByDonatedOnDescIdDesc(userId)
                : records.findByFarmerIdOrderByDonatedOnDescIdDesc(userId);
        BigDecimal total = list.stream().map(DonationRecord::getTotalValue).reduce(BigDecimal.ZERO, BigDecimal::add);
        long counterparts = list.stream().map(x -> organisation ? x.getFarmerId() : x.getOrganisationId()).distinct().count();
        long open = organisation
                ? orgs.findById(userId).filter(DonationOrganisation::isVerified).map(o -> (long) nearbyOffers(userId, false).size()).orElse(0L)
                : offers.countByFarmerIdAndStatus(userId, "OPEN");
        return new Summary(list.size(), total, counterparts, open);
    }

    // ================================================================ housekeeping

    /** Offers nobody collected in time and drives past their last day are closed once a night. */
    @Scheduled(cron = "0 15 0 * * *")
    @Transactional
    public void expireOld() {
        LocalDate today = LocalDate.now();
        for (SurplusOffer o : offers.findByStatusAndCollectByBefore("OPEN", today)) {
            o.setStatus("EXPIRED");
            offers.save(o);
            tell(o.getFarmerId(), "Nobody collected your " + o.getProduct() + " in time",
                    "The offer has closed. If you still have some left, you can sell it cheaper on the Farm Market.");
        }
        for (SurplusOffer o : offers.findByStatusAndCollectBy("CLAIMED", today.minusDays(3))) {
            tell(o.getFarmerId(), "Was your " + o.getProduct() + " collected?",
                    "The collection day has passed. If it was collected, ask the organisation to confirm so your receipt is created.");
        }
        for (DonationPool p : pools.findByStatusAndDeadlineBefore("OPEN", today)) {
            p.setStatus("EXPIRED");
            pools.save(p);
            tell(p.getOrganisationId(), "Your drive \"" + p.getTitle() + "\" has ended", "The last day to give has passed.");
        }
    }

    // ================================================================ helpers

    /** Tells every approved organisation within reach (except one that just handed the offer back). */
    private int notifyNearby(SurplusOffer o, String exceptOrgId) {
        String where = o.getLocation() == null ? "a farm near you" : "a farm in " + o.getLocation();
        int told = 0;
        for (DonationOrganisation org : nearbyOrganisations(o.getLatitude(), o.getLongitude(), o.getLocation())) {
            if (org.getFarmerId().equals(exceptOrgId)) continue;
            tell(org.getFarmerId(), "Fresh produce to collect: " + fmt(o.getQuantity(), o.getUnit()) + " of " + o.getProduct(),
                    "From " + where + ". Please collect it by " + o.getCollectBy().format(DAY) + ". Open Donations to say you will take it.");
            told++;
        }
        return told;
    }

    private List<DonationOrganisation> nearbyOrganisations(Double lat, Double lng, String town) {
        return orgs.findByVerifiedTrue().stream()
                .filter(o -> DonationRules.nearby(o.getLatitude(), o.getLongitude(), o.getServiceRadiusKm(), o.getLocation(), lat, lng, town))
                .toList();
    }

    private DonationRecord record(String source, Long offerId, Long pledgeId, String farmerId, String orgId, String product,
                                  String unit, BigDecimal quantity, BigDecimal valuePerUnit) {
        DonationRecord r = new DonationRecord();
        r.setSource(source);
        r.setOfferId(offerId);
        r.setPledgeId(pledgeId);
        r.setFarmerId(farmerId);
        r.setOrganisationId(orgId);
        r.setProduct(product);
        r.setUnit(unit);
        r.setQuantity(quantity);
        r.setValuePerUnit(valuePerUnit);
        r.setTotalValue(DonationRules.total(quantity, valuePerUnit));
        r.setDonatedOn(LocalDate.now());
        DonationRecord saved = records.save(r);
        saved.setReceiptNumber(DonationRules.receiptNumber(saved.getId(), saved.getDonatedOn()));
        return records.save(saved);
    }

    private ListingResponse createDiscountListing(String farmerId, String product, String category, String unit,
                                                  BigDecimal quantity, BigDecimal price, LocalDate until,
                                                  String location, Double lat, Double lng) {
        ListingRequest lr = new ListingRequest(product, category, null, unit, price, quantity, LocalDate.now(), until,
                "Fresh surplus, priced lower so it sells before it spoils.", location, lat, lng, "ACTIVE", null, null, null);
        return listingService.create(farmerId, lr);
    }

    private BigDecimal priceOrSuggestion(SellAtDiscount body, BigDecimal normalPrice, long daysLeft) {
        if (body != null && body.pricePerUnit() != null) {
            if (body.pricePerUnit().signum() <= 0) throw bad("The price must be more than zero");
            return body.pricePerUnit().setScale(2, RoundingMode.HALF_UP);
        }
        return DonationRules.discountedPrice(normalPrice, DonationRules.suggestedDiscountRate(daysLeft));
    }

    private void validateOffer(OfferRequest r) {
        if (r == null) throw bad("Please fill in what you have to give");
        if (r.product() == null || r.product().isBlank()) throw bad("Please say what produce you have");
        if (r.product().trim().length() > 100) throw bad("The product name is too long (max 100 characters)");
        if (r.unit() == null || !DonationRules.UNITS.contains(r.unit().trim().toLowerCase())) throw bad("Unit must be one of: " + String.join(", ", new TreeSet<>(DonationRules.UNITS)));
        if (r.quantity() == null || r.quantity().signum() <= 0 || r.quantity().compareTo(MAX_QUANTITY) > 0) throw bad("How much you have must be more than zero");
        if (r.valuePerUnit() == null || r.valuePerUnit().signum() <= 0) throw bad("Please say roughly what one " + r.unit().trim().toLowerCase() + " would normally sell for");
        if (r.collectBy() == null) throw bad("Please say the last day the produce is still good to collect");
        if (r.collectBy().isBefore(LocalDate.now())) throw bad("The last day to collect cannot be in the past");
        if (r.category() != null && r.category().length() > 50) throw bad("The category is too long (max 50 characters)");
        if (r.location() != null && r.location().length() > 150) throw bad("The location is too long (max 150 characters)");
        if (r.pickupDetails() != null && r.pickupDetails().length() > 500) throw bad("The pick-up details are too long (max 500 characters)");
        if (r.conditionNote() != null && r.conditionNote().length() > 300) throw bad("The note about the produce is too long (max 300 characters)");
        checkCoordinates(r.latitude(), r.longitude());
    }

    private static void checkCoordinates(Double lat, Double lng) {
        if (lat != null && (lat < -90 || lat > 90)) throw bad("Latitude must be between -90 and 90");
        if (lng != null && (lng < -180 || lng > 180)) throw bad("Longitude must be between -180 and 180");
        if ((lat == null) != (lng == null)) throw bad("Provide both latitude and longitude, or neither");
    }

    private DonationOrganisation requireVerified(String orgId) {
        DonationOrganisation o = orgs.findById(orgId).orElseThrow(() -> forbidden("Please fill in your organisation's details first."));
        if (!o.isVerified()) throw forbidden("Your organisation has not been approved yet. We will tell you as soon as it is.");
        return o;
    }

    private void requireOwner(SurplusOffer o, String farmerId) {
        if (!o.getFarmerId().equals(farmerId)) throw forbidden("You can only change your own offers");
    }

    private void requirePoolOwner(DonationPool p, String orgId) {
        if (!p.getOrganisationId().equals(orgId)) throw forbidden("You can only manage your own drives");
    }

    private void tell(String to, String title, String body) {
        notifications.notify(to, "DONATION", title, body, LINK);
    }

    private Map<String, Farmer> accounts(Collection<String> ids) {
        Set<String> clean = ids.stream().filter(Objects::nonNull).collect(Collectors.toSet());
        if (clean.isEmpty()) return Map.of();
        return farmers.findAllById(clean).stream().collect(Collectors.toMap(Farmer::getId, f -> f));
    }

    private static long daysLeft(LocalDate day) {
        return Math.max(0, ChronoUnit.DAYS.between(LocalDate.now(), day));
    }

    private static String fmt(BigDecimal q, String unit) {
        return q.stripTrailingZeros().toPlainString() + " " + unit;
    }

    private static String blankToNull(String s) { return (s == null || s.isBlank()) ? null : s.trim(); }

    // ---------------------------------------------------------------- views

    private OrganisationView orgView(DonationOrganisation o, Farmer account, boolean includePrivate) {
        return new OrganisationView(o.getFarmerId(), account == null ? "Organisation" : account.getName(),
                includePrivate && account != null ? account.getContact() : null, o.getOrgType(),
                includePrivate ? o.getRegistrationNumber() : null, o.getPboNumber(), o.getPboNumber() != null,
                o.getAddress(), o.getLocation(), o.getLatitude(), o.getLongitude(), o.getServiceRadiusKm(), o.getAbout(),
                o.isVerified(), o.getVerifiedAt(), o.getCreatedAt());
    }

    /** viewerOrg is the viewing organisation (for distances), or null for a farmer. */
    private List<OfferView> offerViews(List<SurplusOffer> list, String viewerId, DonationOrganisation viewerOrg) {
        if (list.isEmpty()) return List.of();
        Set<String> ids = new HashSet<>();
        for (SurplusOffer o : list) { ids.add(o.getFarmerId()); if (o.getClaimedBy() != null) ids.add(o.getClaimedBy()); }
        Map<String, Farmer> people = accounts(ids);
        Map<Long, Long> recordIds = records.findBySourceAndOfferIdIn("OFFER", list.stream().map(SurplusOffer::getId).toList())
                .stream().collect(Collectors.toMap(DonationRecord::getOfferId, DonationRecord::getId, (a, b) -> a));
        List<OfferView> out = new ArrayList<>();
        for (SurplusOffer o : list) {
            boolean mine = o.getFarmerId().equals(viewerId);
            boolean claimedByMe = viewerId.equals(o.getClaimedBy());
            boolean reveal = mine || claimedByMe;
            Farmer farmer = people.get(o.getFarmerId());
            Farmer claimer = o.getClaimedBy() == null ? null : people.get(o.getClaimedBy());
            Double distance = null;
            if (viewerOrg != null && viewerOrg.getLatitude() != null && o.getLatitude() != null) {
                distance = Math.round(DonationRules.distanceKm(viewerOrg.getLatitude(), viewerOrg.getLongitude(),
                        o.getLatitude(), o.getLongitude()) * 10.0) / 10.0;
            }
            out.add(new OfferView(o.getId(), o.getProduct(), o.getCategory(), o.getUnit(), o.getQuantity(), o.getValuePerUnit(),
                    DonationRules.total(o.getQuantity(), o.getValuePerUnit()), o.getCollectBy(), daysLeft(o.getCollectBy()),
                    o.getLocation(), distance, o.getConditionNote(), o.getStatus(),
                    reveal && farmer != null ? farmer.getName() : null, reveal && farmer != null ? farmer.getContact() : null,
                    reveal ? o.getPickupDetails() : null,
                    (mine || claimedByMe) ? o.getClaimedBy() : null, (mine || claimedByMe) && claimer != null ? claimer.getName() : null,
                    o.getClaimedAt(), o.getReceivedAt(), mine ? o.getListingId() : null, recordIds.get(o.getId()), mine,
                    offerActions(o, mine, claimedByMe, viewerOrg != null), o.getCreatedAt()));
        }
        return out;
    }

    private static List<String> offerActions(SurplusOffer o, boolean mine, boolean claimedByMe, boolean viewerIsOrg) {
        if (mine) {
            if ("OPEN".equals(o.getStatus())) return List.of("SELL_AT_DISCOUNT", "CANCEL");
            if ("CLAIMED".equals(o.getStatus())) return List.of("CANCEL");
        } else if (viewerIsOrg) {
            if ("OPEN".equals(o.getStatus())) return List.of("CLAIM");
            if ("CLAIMED".equals(o.getStatus()) && claimedByMe) return List.of("RECEIVED", "RELEASE");
        }
        return List.of();
    }

    private List<PoolView> poolViews(List<DonationPool> list, String viewerId) {
        if (list.isEmpty()) return List.of();
        Map<String, Farmer> people = accounts(list.stream().map(DonationPool::getOrganisationId).collect(Collectors.toSet()));
        Map<String, DonationOrganisation> orgMap = orgs.findAllById(people.keySet()).stream()
                .collect(Collectors.toMap(DonationOrganisation::getFarmerId, o -> o));
        List<Long> ids = list.stream().map(DonationPool::getId).toList();
        Map<Long, Integer> counts = new HashMap<>();
        for (String status : List.of("PLEDGED", "RECEIVED")) {
            for (PoolPledge pl : pledges.findByPoolIdInAndStatus(ids, status)) counts.merge(pl.getPoolId(), 1, Integer::sum);
        }
        LocalDate today = LocalDate.now();
        List<PoolView> out = new ArrayList<>();
        for (DonationPool p : list) {
            Farmer account = people.get(p.getOrganisationId());
            DonationOrganisation org = orgMap.get(p.getOrganisationId());
            out.add(new PoolView(p.getId(), p.getOrganisationId(), account == null ? "Organisation" : account.getName(),
                    org == null ? null : org.getLocation(), org != null && org.getPboNumber() != null, p.getTitle(), p.getProduct(),
                    p.getUnit(), p.getTargetQuantity(), p.getPledgedQuantity(),
                    p.getTargetQuantity().subtract(p.getPledgedQuantity()).max(BigDecimal.ZERO), p.getDescription(), p.getDeadline(),
                    p.getDeadline() == null ? null : Math.max(0, ChronoUnit.DAYS.between(today, p.getDeadline())),
                    p.getStatus(), counts.getOrDefault(p.getId(), 0), p.getOrganisationId().equals(viewerId), p.getCreatedAt()));
        }
        return out;
    }

    private List<PledgeView> pledgeViews(List<PoolPledge> list, String viewerId) {
        if (list.isEmpty()) return List.of();
        Map<Long, DonationPool> poolMap = pools.findAllById(list.stream().map(PoolPledge::getPoolId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(DonationPool::getId, p -> p));
        Set<String> ids = new HashSet<>();
        for (PoolPledge pl : list) ids.add(pl.getFarmerId());
        for (DonationPool p : poolMap.values()) ids.add(p.getOrganisationId());
        Map<String, Farmer> people = accounts(ids);
        Map<Long, Long> recordIds = records.findBySourceAndPledgeIdIn("POOL", list.stream().map(PoolPledge::getId).toList())
                .stream().collect(Collectors.toMap(DonationRecord::getPledgeId, DonationRecord::getId, (a, b) -> a));
        List<PledgeView> out = new ArrayList<>();
        for (PoolPledge pl : list) {
            DonationPool p = poolMap.get(pl.getPoolId());
            boolean mine = pl.getFarmerId().equals(viewerId);
            boolean ownerViewing = p != null && p.getOrganisationId().equals(viewerId);
            Farmer farmer = people.get(pl.getFarmerId());
            Farmer org = p == null ? null : people.get(p.getOrganisationId());
            out.add(new PledgeView(pl.getId(), pl.getPoolId(), p == null ? null : p.getTitle(), org == null ? null : org.getName(),
                    p == null ? null : p.getProduct(), p == null ? null : p.getUnit(), pl.getQuantity(), pl.getValuePerUnit(),
                    pl.getStatus(), (mine || ownerViewing) && farmer != null ? farmer.getName() : null,
                    ownerViewing && farmer != null ? farmer.getContact() : null, recordIds.get(pl.getId()), mine,
                    pl.getCreatedAt(), pl.getReceivedAt()));
        }
        return out;
    }

    private List<RecordView> recordViews(List<DonationRecord> list) {
        if (list.isEmpty()) return List.of();
        Set<String> ids = new HashSet<>();
        for (DonationRecord r : list) { ids.add(r.getFarmerId()); ids.add(r.getOrganisationId()); }
        Map<String, Farmer> people = accounts(ids);
        Map<String, DonationOrganisation> orgMap = orgs.findAllById(list.stream().map(DonationRecord::getOrganisationId).collect(Collectors.toSet()))
                .stream().collect(Collectors.toMap(DonationOrganisation::getFarmerId, o -> o));
        List<RecordView> out = new ArrayList<>();
        for (DonationRecord r : list) {
            Farmer farmer = people.get(r.getFarmerId());
            Farmer orgAccount = people.get(r.getOrganisationId());
            DonationOrganisation org = orgMap.get(r.getOrganisationId());
            out.add(new RecordView(r.getId(), r.getReceiptNumber(), r.getSource(), r.getProduct(), r.getUnit(), r.getQuantity(),
                    r.getValuePerUnit(), r.getTotalValue(), r.getDonatedOn(),
                    farmer == null ? "Farmer" : farmer.getName(), farmer == null ? null : farmer.getLocation(),
                    r.getOrganisationId(), orgAccount == null ? "Organisation" : orgAccount.getName(),
                    org == null ? null : org.getOrgType(), org == null ? null : org.getLocation(), org == null ? null : org.getAddress(),
                    org == null ? null : org.getRegistrationNumber(), org == null ? null : org.getPboNumber(),
                    org != null && org.getPboNumber() != null));
        }
        return out;
    }

    private static ResponseStatusException bad(String m) { return new ResponseStatusException(HttpStatus.BAD_REQUEST, m); }
    private static ResponseStatusException forbidden(String m) { return new ResponseStatusException(HttpStatus.FORBIDDEN, m); }
    private static ResponseStatusException notFound(String m) { return new ResponseStatusException(HttpStatus.NOT_FOUND, m); }
    private static ResponseStatusException conflict(String m) { return new ResponseStatusException(HttpStatus.CONFLICT, m); }
}
