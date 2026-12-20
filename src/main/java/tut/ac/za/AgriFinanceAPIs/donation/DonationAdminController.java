package tut.ac.za.AgriFinanceAPIs.donation;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import tut.ac.za.AgriFinanceAPIs.common.Roles;
import tut.ac.za.AgriFinanceAPIs.donation.DonationDtos.Decision;
import tut.ac.za.AgriFinanceAPIs.donation.DonationDtos.OrganisationView;

import java.util.List;

/** Administrators approve the organisations that may receive produce. /api/admin/** already requires the ADMIN role. */
@RestController
@RequestMapping("/api/admin/donations")
public class DonationAdminController {

    private final DonationService service;

    public DonationAdminController(DonationService service) {
        this.service = service;
    }

    @GetMapping("/organisations")
    public List<OrganisationView> organisations(Authentication auth) {
        Roles.require(auth, Roles.ADMIN);
        return service.organisations();
    }

    @PostMapping("/organisations/{id}/decision")
    public OrganisationView decide(@PathVariable String id, @RequestBody Decision body, Authentication auth) {
        Roles.require(auth, Roles.ADMIN);
        return service.decide(id, body, auth.getName());
    }
}
