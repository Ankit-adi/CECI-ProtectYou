package com.protectyou.claims.seed;

import com.protectyou.claims.domain.Adjuster;
import com.protectyou.claims.domain.Claim;
import com.protectyou.claims.domain.ClaimEvent;
import com.protectyou.claims.domain.ClaimStatus;
import com.protectyou.claims.domain.Claimant;
import com.protectyou.claims.domain.EventType;
import com.protectyou.claims.domain.LineOfBusiness;
import com.protectyou.claims.domain.MarketCode;
import com.protectyou.claims.domain.Policy;
import com.protectyou.claims.domain.Priority;
import com.protectyou.claims.domain.Repairer;
import com.protectyou.claims.repository.AdjusterRepository;
import com.protectyou.claims.repository.ClaimEventRepository;
import com.protectyou.claims.repository.ClaimRepository;
import com.protectyou.claims.repository.ClaimantRepository;
import com.protectyou.claims.repository.PolicyRepository;
import com.protectyou.claims.repository.RepairerRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SeedDataLoader implements CommandLineRunner {

    private final AdjusterRepository adjusters;
    private final ClaimantRepository claimants;
    private final PolicyRepository policies;
    private final RepairerRepository repairers;
    private final ClaimRepository claims;
    private final ClaimEventRepository events;

    public SeedDataLoader(
            AdjusterRepository adjusters,
            ClaimantRepository claimants,
            PolicyRepository policies,
            RepairerRepository repairers,
            ClaimRepository claims,
            ClaimEventRepository events
    ) {
        this.adjusters = adjusters;
        this.claimants = claimants;
        this.policies = policies;
        this.repairers = repairers;
        this.claims = claims;
        this.events = events;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (claims.count() > 0) {
            return;
        }
        Instant now = Instant.parse("2026-12-20T03:00:00Z");

        Adjuster uk = adjusters.save(new Adjuster("adj-uk-1", "Amira Shah", MarketCode.UK));
        Adjuster ie = adjusters.save(new Adjuster("adj-ie-1", "Siobhan Kelly", MarketCode.IE));
        Adjuster de = adjusters.save(new Adjuster("adj-de-1", "Lukas Weber", MarketCode.DE));
        Adjuster fr = adjusters.save(new Adjuster("adj-fr-1", "Camille Dubois", MarketCode.FR));
        Adjuster nl = adjusters.save(new Adjuster("adj-nl-1", "Daan Visser", MarketCode.NL));
        Adjuster es = adjusters.save(new Adjuster("adj-es-1", "Lucia Navarro", MarketCode.ES));

        Repairer ukRepair = repairers.save(new Repairer("rep-uk-1", "Thames Motor Works", MarketCode.UK));
        Repairer ieRepair = repairers.save(new Repairer("rep-ie-1", "Liffey Coachworks", MarketCode.IE));
        Repairer deRepair = repairers.save(new Repairer("rep-de-1", "Rhein Autohaus", MarketCode.DE));
        Repairer frRepair = repairers.save(new Repairer("rep-fr-1", "Atelier Rhone", MarketCode.FR));
        Repairer nlRepair = repairers.save(new Repairer("rep-nl-1", "Canal Body Shop", MarketCode.NL));
        Repairer esRepair = repairers.save(new Repairer("rep-es-1", "Taller Iberia", MarketCode.ES));
        Repairer ukProp = repairers.save(new Repairer("rep-uk-2", "Northern Restore", MarketCode.UK));
        Repairer deProp = repairers.save(new Repairer("rep-de-2", "Bauwerk Schaden", MarketCode.DE));

        record SeedClaim(
                String id, String number, MarketCode market, LineOfBusiness lob, String currency,
                String claimantName, String email, String phone, String address,
                Repairer repairer, String assigneeId, ClaimStatus status, Priority priority,
                int daysAgo, String description, String location, String vehicle, String property, String reserve
        ) {
        }

        List<SeedClaim> seed = List.of(
                new SeedClaim("clm-1001", "PY-UK-1001", MarketCode.UK, LineOfBusiness.MOTOR, "GBP",
                        "Hannah Cole", "hannah.cole@example.com", "+44 7700 900101", "14 King Street, Leeds",
                        ukRepair, uk.getId(), ClaimStatus.UNDER_REVIEW, Priority.HIGH, 2,
                        "Rear-end collision at a roundabout", "Leeds", "YK21 HXJ", null, "2450.00"),
                new SeedClaim("clm-1002", "PY-UK-1002", MarketCode.UK, LineOfBusiness.PROPERTY, "GBP",
                        "Owen Briggs", "owen.briggs@example.com", "+44 7700 900102", "8 Harbour Road, Bristol",
                        ukProp, uk.getId(), ClaimStatus.ADDITIONAL_INFO_REQUIRED, Priority.MEDIUM, 5,
                        "Escape of water from upstairs bathroom", "Bristol", null, "BRS-PROP-441", "6800.00"),
                new SeedClaim("clm-1003", "PY-UK-1003", MarketCode.UK, LineOfBusiness.MOTOR, "GBP",
                        "Priya Nair", "priya.nair@example.com", "+44 7700 900103", "22 Mill Lane, Manchester",
                        ukRepair, uk.getId(), ClaimStatus.ASSIGNED, Priority.CRITICAL, 1,
                        "Theft of catalytic converter overnight", "Manchester", "MA19 KLM", null, "1900.00"),
                new SeedClaim("clm-1004", "PY-IE-1004", MarketCode.IE, LineOfBusiness.MOTOR, "EUR",
                        "Cian Murphy", "cian.murphy@example.com", "+353 85 000 1004", "5 Quay Street, Galway",
                        ieRepair, ie.getId(), ClaimStatus.UNDER_REVIEW, Priority.HIGH, 3,
                        "Side impact at a junction", "Galway", "191-G-4421", null, "3100.00"),
                new SeedClaim("clm-1005", "PY-IE-1005", MarketCode.IE, LineOfBusiness.PROPERTY, "EUR",
                        "Aoife Byrne", "aoife.byrne@example.com", "+353 85 000 1005", "19 South Mall, Cork",
                        null, ie.getId(), ClaimStatus.APPROVED, Priority.MEDIUM, 8,
                        "Storm damage to roof tiles", "Cork", null, "ORK-PROP-118", "9200.00"),
                new SeedClaim("clm-1006", "PY-DE-1006", MarketCode.DE, LineOfBusiness.MOTOR, "EUR",
                        "Jonas Keller", "jonas.keller@example.com", "+49 151 00001006", "12 Lindenstrasse, Cologne",
                        deRepair, de.getId(), ClaimStatus.UNDER_REVIEW, Priority.LOW, 4,
                        "Windscreen cracked by road debris", "Cologne", "K-PY 1006", null, "780.00"),
                new SeedClaim("clm-1007", "PY-DE-1007", MarketCode.DE, LineOfBusiness.PROPERTY, "EUR",
                        "Marta Vogel", "marta.vogel@example.com", "+49 151 00001007", "3 Hafenweg, Hamburg",
                        deProp, de.getId(), ClaimStatus.ADDITIONAL_INFO_REQUIRED, Priority.HIGH, 6,
                        "Kitchen fire with smoke damage", "Hamburg", null, "HH-PROP-207", "15400.00"),
                new SeedClaim("clm-1008", "PY-FR-1008", MarketCode.FR, LineOfBusiness.MOTOR, "EUR",
                        "Louis Martin", "louis.martin@example.com", "+33 6 00 00 10 08", "7 Rue Victor Hugo, Lyon",
                        frRepair, fr.getId(), ClaimStatus.ASSIGNED, Priority.MEDIUM, 1,
                        "Parking scrape on rear bumper", "Lyon", "FR-1008-LY", null, "640.00"),
                new SeedClaim("clm-1009", "PY-FR-1009", MarketCode.FR, LineOfBusiness.PROPERTY, "EUR",
                        "Ines Laurent", "ines.laurent@example.com", "+33 6 00 00 10 09", "41 Rue Nationale, Lille",
                        null, fr.getId(), ClaimStatus.SUBMITTED, Priority.HIGH, 0,
                        "Burst pipe in rented apartment", "Lille", null, "LIL-PROP-55", "4300.00"),
                new SeedClaim("clm-1010", "PY-NL-1010", MarketCode.NL, LineOfBusiness.MOTOR, "EUR",
                        "Sanne de Vries", "sanne.devries@example.com", "+31 6 00001010", "9 Prinsengracht, Amsterdam",
                        nlRepair, nl.getId(), ClaimStatus.UNDER_REVIEW, Priority.CRITICAL, 2,
                        "Cyclist collision with wing mirror and door", "Amsterdam", "NL-10-PY", null, "1750.00"),
                new SeedClaim("clm-1011", "PY-NL-1011", MarketCode.NL, LineOfBusiness.PROPERTY, "EUR",
                        "Bram Jansen", "bram.jansen@example.com", "+31 6 00001011", "16 Oudegracht, Utrecht",
                        null, nl.getId(), ClaimStatus.REJECTED, Priority.LOW, 10,
                        "Claimed jewellery loss without evidence", "Utrecht", null, "UTR-PROP-90", "0.00"),
                new SeedClaim("clm-1012", "PY-ES-1012", MarketCode.ES, LineOfBusiness.MOTOR, "EUR",
                        "Mateo Ruiz", "mateo.ruiz@example.com", "+34 600 001012", "28 Calle Mayor, Valencia",
                        esRepair, es.getId(), ClaimStatus.UNDER_REVIEW, Priority.MEDIUM, 3,
                        "Hail damage across bonnet and roof", "Valencia", "1234 PYE", null, "2200.00"),
                new SeedClaim("clm-1013", "PY-ES-1013", MarketCode.ES, LineOfBusiness.PROPERTY, "EUR",
                        "Elena Costa", "elena.costa@example.com", "+34 600 001013", "4 Paseo Maritimo, Malaga",
                        null, es.getId(), ClaimStatus.SETTLED, Priority.MEDIUM, 14,
                        "Balcony flood after heavy rain", "Malaga", null, "AGP-PROP-12", "5100.00"),
                new SeedClaim("clm-1014", "PY-UK-1014", MarketCode.UK, LineOfBusiness.MOTOR, "GBP",
                        "Noah Patel", "noah.patel@example.com", "+44 7700 900114", "31 Queen Street, Cardiff",
                        ukRepair, uk.getId(), ClaimStatus.APPROVED, Priority.HIGH, 7,
                        "Motorway shunt with airbag deployment", "Cardiff", "CF21 PYQ", null, "8700.00"),
                new SeedClaim("clm-1015", "PY-DE-1015", MarketCode.DE, LineOfBusiness.MOTOR, "EUR",
                        "Lea Hoffmann", "lea.hoffmann@example.com", "+49 151 00001015", "18 Marktplatz, Munich",
                        deRepair, de.getId(), ClaimStatus.CLOSED, Priority.LOW, 20,
                        "Minor bumper damage settled last month", "Munich", "M-PY 1015", null, "450.00"),
                new SeedClaim("clm-1016", "PY-IE-1016", MarketCode.IE, LineOfBusiness.MOTOR, "EUR",
                        "Padraig Doyle", "padraig.doyle@example.com", "+353 85 000 1016", "2 Shop Street, Limerick",
                        ieRepair, ie.getId(), ClaimStatus.ASSIGNED, Priority.HIGH, 1,
                        "Hit while parked outside school", "Limerick", "211-L-7788", null, "1280.00"),
                new SeedClaim("clm-1017", "PY-FR-1017", MarketCode.FR, LineOfBusiness.MOTOR, "EUR",
                        "Chloe Bernard", "chloe.bernard@example.com", "+33 6 00 00 10 17", "11 Rue de la Paix, Paris",
                        frRepair, fr.getId(), ClaimStatus.ADDITIONAL_INFO_REQUIRED, Priority.CRITICAL, 4,
                        "Multi-vehicle collision on the peripherique", "Paris", "FR-1017-PA", null, "11200.00"),
                new SeedClaim("clm-1018", "PY-NL-1018", MarketCode.NL, LineOfBusiness.PROPERTY, "EUR",
                        "Noor Bakker", "noor.bakker@example.com", "+31 6 00001018", "6 Grote Markt, Groningen",
                        null, nl.getId(), ClaimStatus.UNDER_REVIEW, Priority.MEDIUM, 2,
                        "Broken window after attempted burglary", "Groningen", null, "GRO-PROP-33", "1600.00"),
                new SeedClaim("clm-1019", "PY-ES-1019", MarketCode.ES, LineOfBusiness.MOTOR, "EUR",
                        "Hugo Serrano", "hugo.serrano@example.com", "+34 600 001019", "15 Gran Via, Madrid",
                        esRepair, es.getId(), ClaimStatus.SUBMITTED, Priority.HIGH, 0,
                        "Taxi collision at a pedestrian crossing", "Madrid", "9012 PYM", null, "3400.00"),
                new SeedClaim("clm-1020", "PY-UK-1020", MarketCode.UK, LineOfBusiness.PROPERTY, "GBP",
                        "Grace Ellis", "grace.ellis@example.com", "+44 7700 900120", "10 Castle Street, Edinburgh",
                        ukProp, uk.getId(), ClaimStatus.UNDER_REVIEW, Priority.CRITICAL, 9,
                        "Roof leak affecting electrics after storm", "Edinburgh", null, "EDI-PROP-77", "12100.00")
        );

        int index = 1;
        for (SeedClaim item : seed) {
            Claimant claimant = claimants.save(new Claimant(
                    "clt-" + index, item.claimantName(), item.email(), item.phone(), item.address()));
            Policy policy = policies.save(new Policy(
                    "pol-" + index,
                    "POL-" + item.market() + "-" + (1000 + index),
                    item.market(),
                    item.lob(),
                    claimant,
                    item.currency()
            ));
            Instant created = now.minus(item.daysAgo(), ChronoUnit.DAYS);
            Claim claim = new Claim(
                    item.id(),
                    item.number(),
                    policy,
                    claimant,
                    item.repairer(),
                    item.assigneeId(),
                    item.status(),
                    item.priority(),
                    LocalDate.of(2026, 12, 10).minusDays(item.daysAgo()),
                    item.description(),
                    item.location(),
                    item.vehicle(),
                    item.property(),
                    new BigDecimal(item.reserve()),
                    created
            );
            claims.save(claim);
            events.save(new ClaimEvent(
                    UUID.randomUUID().toString(),
                    claim.getId(),
                    EventType.CLAIM_SUBMITTED,
                    "system",
                    "Claim submitted for " + claimant.getName(),
                    created
            ));
            index++;
        }
    }
}
