package tut.ac.za.AgriFinanceAPIs.admin;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tut.ac.za.AgriFinanceAPIs.common.Roles;
import tut.ac.za.AgriFinanceAPIs.donation.*;
import tut.ac.za.AgriFinanceAPIs.farmer.Farmer;
import tut.ac.za.AgriFinanceAPIs.farmer.FarmerRepository;
import tut.ac.za.AgriFinanceAPIs.privacy.PrivacyService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Demo data for the community donation module (APP_DEMO_SEED=true): one approved children's home, one organisation
 * still waiting for approval, an open offer, an open drive with a pledge and one finished donation with a receipt.
 * It is separate from DemoDataSeeder so that databases which were already seeded still receive it. Runs once.
 * Accounts (password Demo@2026): 0740000001 approved organisation, 0740000002 organisation waiting for approval.
 */
@Component
@Order(3)
public class DonationDemoSeeder implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DonationDemoSeeder.class);

    private final boolean enabled;
    private final FarmerRepository farmers;
    private final PasswordEncoder encoder;
    private final PrivacyService privacy;
    private final DonationOrganisationRepository orgs;
    private final SurplusOfferRepository offers;
    private final DonationPoolRepository pools;
    private final PoolPledgeRepository pledges;
    private final DonationRecordRepository records;

    public DonationDemoSeeder(@Value("${app.demo.seed:false}") boolean enabled, FarmerRepository farmers, PasswordEncoder encoder,
                              PrivacyService privacy, DonationOrganisationRepository orgs, SurplusOfferRepository offers,
                              DonationPoolRepository pools, PoolPledgeRepository pledges, DonationRecordRepository records) {
        this.enabled = enabled;
        this.farmers = farmers;
        this.encoder = encoder;
        this.privacy = privacy;
        this.orgs = orgs;
        this.offers = offers;
        this.pools = pools;
        this.pledges = pledges;
        this.records = records;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (!enabled || farmers.findByContact("0740000001").isPresent()) return;
        Farmer sipho = farmers.findByContact("0710000002").orElse(null);
        Farmer thandi = farmers.findByContact("0710000001").orElse(null);
        if (sipho == null || thandi == null) return;
        log.warn("APP_DEMO_SEED=true: creating demo donation organisations (password {}).", DemoDataSeeder.PASSWORD);

        Farmer home = account("0740000001", "Seshego Children's Home (demo)", "Polokwane, Limpopo", "home@demo.agritech");
        org(home, "ORPHANAGE", "012-345 NPO", "930012345", "12 Mphahlele Street, Seshego", "Polokwane, Limpopo", -23.86, 29.40, true,
                "A home for 40 children. We cook every day and are always short of fresh vegetables.");
        Farmer kitchen = account("0740000002", "Hope Soup Kitchen (demo)", "Tzaneen, Limpopo", null);
        org(kitchen, "FOOD_BANK", "098-765 NPO", null, null, "Tzaneen, Limpopo", null, null, false,
                "Serves 150 hot meals every weekday.");

        SurplusOffer o = new SurplusOffer();
        o.setFarmerId(sipho.getId());
        o.setProduct("Spinach");
        o.setCategory("Vegetables");
        o.setUnit("bunch");
        o.setQuantity(new BigDecimal("60"));
        o.setValuePerUnit(new BigDecimal("12.00"));
        o.setCollectBy(LocalDate.now().plusDays(2));
        o.setLocation("Polokwane, Limpopo");
        o.setLatitude(-23.90);
        o.setLongitude(29.45);
        o.setPickupDetails("Sipho's plot, 3 km past the Polokwane showgrounds on the Seshego road. Phone when you arrive.");
        o.setConditionNote("Picked this morning. Ripe now, will wilt in about 3 days.");
        offers.save(o);

        DonationPool pool = new DonationPool();
        pool.setOrganisationId(home.getId());
        pool.setTitle("Maize meal for the school feeding scheme");
        pool.setProduct("Maize meal");
        pool.setUnit("kg");
        pool.setTargetQuantity(new BigDecimal("200"));
        pool.setPledgedQuantity(new BigDecimal("50"));
        pool.setDescription("Porridge for 40 children, five mornings a week, for a month.");
        pool.setDeadline(LocalDate.now().plusDays(14));
        DonationPool savedPool = pools.save(pool);
        PoolPledge pledge = new PoolPledge();
        pledge.setPoolId(savedPool.getId());
        pledge.setFarmerId(thandi.getId());
        pledge.setQuantity(new BigDecimal("50"));
        pledge.setValuePerUnit(new BigDecimal("14.00"));
        pledges.save(pledge);

        DonationRecord r = new DonationRecord();
        r.setSource("OFFER");
        r.setFarmerId(sipho.getId());
        r.setOrganisationId(home.getId());
        r.setProduct("Cabbage");
        r.setUnit("head");
        r.setQuantity(new BigDecimal("25"));
        r.setValuePerUnit(new BigDecimal("18.00"));
        r.setTotalValue(DonationRules.total(r.getQuantity(), r.getValuePerUnit()));
        r.setDonatedOn(LocalDate.now().minusDays(9));
        DonationRecord saved = records.save(r);
        saved.setReceiptNumber(DonationRules.receiptNumber(saved.getId(), saved.getDonatedOn()));
        records.save(saved);
    }

    private Farmer account(String contact, String name, String location, String email) {
        Farmer f = new Farmer();
        f.setContact(contact);
        f.setName(name);
        f.setLocation(location);
        f.setEmail(email);
        f.setRole(Roles.CHARITY);
        f.setPasswordHash(encoder.encode(DemoDataSeeder.PASSWORD));
        Farmer saved = farmers.save(f);
        privacy.record(saved.getId(), "TERMS", true);
        privacy.record(saved.getId(), "PRIVACY", true);
        return saved;
    }

    private void org(Farmer account, String type, String registration, String pbo, String address, String town,
                     Double lat, Double lng, boolean verified, String about) {
        DonationOrganisation o = new DonationOrganisation();
        o.setFarmerId(account.getId());
        o.setOrgType(type);
        o.setRegistrationNumber(registration);
        o.setPboNumber(pbo);
        o.setAddress(address);
        o.setLocation(town);
        o.setLatitude(lat);
        o.setLongitude(lng);
        o.setServiceRadiusKm(50);
        o.setAbout(about);
        o.setVerified(verified);
        if (verified) o.setVerifiedAt(LocalDateTime.now());
        orgs.save(o);
    }
}
