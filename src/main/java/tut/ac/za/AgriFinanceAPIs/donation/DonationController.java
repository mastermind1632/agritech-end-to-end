package tut.ac.za.AgriFinanceAPIs.donation;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tut.ac.za.AgriFinanceAPIs.common.Roles;
import tut.ac.za.AgriFinanceAPIs.donation.DonationDtos.*;

import java.util.List;

/**
 * Community donations. The acting user is always the login token, never a field in the body. Farmers offer produce
 * and pledge to drives; community organisations (role CHARITY) collect and run drives; administrators approve
 * organisations under /api/admin/donations.
 */
@RestController
@RequestMapping("/api/donations")
public class DonationController {

    private final DonationService service;

    public DonationController(DonationService service) {
        this.service = service;
    }

    // ---------------------------------------------------------------- organisation profile

    /** The signed-in organisation's own details, or nothing yet if it has not filled them in. */
    @GetMapping("/organisation/me")
    public OrganisationView myOrganisation(Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.myOrganisation(auth.getName());
    }

    @PutMapping("/organisation/me")
    public OrganisationView saveOrganisation(@RequestBody OrganisationRequest request, Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.saveOrganisation(auth.getName(), request);
    }

    // ---------------------------------------------------------------- surplus produce: farmer

    @PostMapping("/offers/preview")
    public OptionsView preview(@RequestBody OfferRequest request, Authentication auth) {
        Roles.require(auth, Roles.FARMER);
        return service.preview(request);
    }

    @PostMapping("/offers")
    @ResponseStatus(HttpStatus.CREATED)
    public OfferView create(@RequestBody OfferRequest request, Authentication auth) {
        Roles.require(auth, Roles.FARMER);
        return service.create(auth.getName(), request);
    }

    @GetMapping("/offers/mine")
    public List<OfferView> mine(Authentication auth) {
        Roles.require(auth, Roles.FARMER);
        return service.mine(auth.getName());
    }

    @PostMapping("/offers/{id}/cancel")
    public OfferView cancel(@PathVariable Long id, Authentication auth) {
        Roles.require(auth, Roles.FARMER);
        return service.cancel(auth.getName(), id);
    }

    @PostMapping("/offers/{id}/sell-at-discount")
    public OfferView switchToSale(@PathVariable Long id, @RequestBody(required = false) SellAtDiscount body, Authentication auth) {
        Roles.require(auth, Roles.FARMER);
        return service.switchToSale(auth.getName(), id, body);
    }

    /** Sells at a discount straight from the options screen, without posting an offer first. */
    @PostMapping("/sell-at-discount")
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResult sellAtDiscount(@RequestBody OfferRequest request, @RequestParam(name = "price", required = false) java.math.BigDecimal price,
                                     Authentication auth) {
        Roles.require(auth, Roles.FARMER);
        return service.sellAtDiscount(auth.getName(), request, price == null ? null : new SellAtDiscount(price));
    }

    // ---------------------------------------------------------------- surplus produce: organisation

    @GetMapping("/offers/nearby")
    public List<OfferView> nearby(@RequestParam(name = "all", defaultValue = "false") boolean all, Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.nearbyOffers(auth.getName(), all);
    }

    @GetMapping("/offers/claimed")
    public List<OfferView> claimed(Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.claimed(auth.getName());
    }

    @PostMapping("/offers/{id}/claim")
    public OfferView claim(@PathVariable Long id, Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.claim(auth.getName(), id);
    }

    @PostMapping("/offers/{id}/release")
    public OfferView release(@PathVariable Long id, Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.release(auth.getName(), id);
    }

    @PostMapping("/offers/{id}/received")
    public OfferView received(@PathVariable Long id, @RequestBody(required = false) Received body, Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.received(auth.getName(), id, body);
    }

    // ---------------------------------------------------------------- pooled drives

    @GetMapping("/pools")
    public List<PoolView> pools(@RequestParam(name = "status", defaultValue = "open") String status, Authentication auth) {
        return service.listPools(status, auth.getName());
    }

    @GetMapping("/pools/mine")
    public List<PoolView> minePools(Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.minePools(auth.getName());
    }

    @PostMapping("/pools")
    @ResponseStatus(HttpStatus.CREATED)
    public PoolView createPool(@RequestBody PoolRequest request, Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.createPool(auth.getName(), request);
    }

    @PostMapping("/pools/{id}/close")
    public PoolView closePool(@PathVariable Long id, Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.closePool(auth.getName(), id);
    }

    @GetMapping("/pools/{id}/pledges")
    public List<PledgeView> poolPledges(@PathVariable Long id, Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.poolPledges(auth.getName(), id);
    }

    @PostMapping("/pools/{id}/pledge")
    @ResponseStatus(HttpStatus.CREATED)
    public PledgeView pledge(@PathVariable Long id, @RequestBody PledgeRequest request, Authentication auth) {
        Roles.require(auth, Roles.FARMER);
        return service.pledge(auth.getName(), id, request);
    }

    @GetMapping("/pledges/mine")
    public List<PledgeView> myPledges(Authentication auth) {
        Roles.require(auth, Roles.FARMER);
        return service.myPledges(auth.getName());
    }

    @PostMapping("/pledges/{id}/cancel")
    public PledgeView cancelPledge(@PathVariable Long id, Authentication auth) {
        Roles.require(auth, Roles.FARMER);
        return service.cancelPledge(auth.getName(), id);
    }

    @PostMapping("/pledges/{id}/received")
    public PledgeView pledgeReceived(@PathVariable Long id, Authentication auth) {
        Roles.require(auth, Roles.CHARITY);
        return service.pledgeReceived(auth.getName(), id);
    }

    // ---------------------------------------------------------------- records, receipts, summary

    @GetMapping("/records")
    public List<RecordView> records(Authentication auth) {
        Roles.require(auth, Roles.FARMER, Roles.CHARITY);
        return service.records(auth.getName(), Roles.has(auth, Roles.CHARITY));
    }

    @GetMapping("/records/{id}")
    public RecordView receipt(@PathVariable Long id, Authentication auth) {
        return service.receipt(id, auth.getName(), Roles.isAdmin(auth));
    }

    @GetMapping("/summary")
    public Summary summary(Authentication auth) {
        Roles.require(auth, Roles.FARMER, Roles.CHARITY);
        return service.summary(auth.getName(), Roles.has(auth, Roles.CHARITY));
    }
}
