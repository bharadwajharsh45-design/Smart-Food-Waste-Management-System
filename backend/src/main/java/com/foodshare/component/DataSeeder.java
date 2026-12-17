package com.foodshare.component;

import com.foodshare.model.*;
import com.foodshare.repository.CollectionRequestRepository;
import com.foodshare.repository.DonationRepository;
import com.foodshare.repository.DonorRepository;
import com.foodshare.repository.NgoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Seeds realistic initial data into MySQL when the database is empty.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final DonorRepository donorRepository;
    private final NgoRepository ngoRepository;
    private final DonationRepository donationRepository;
    private final CollectionRequestRepository collectionRequestRepository;

    @Value("${app.seed-data:true}")
    private boolean seedDataEnabled;

    @Autowired
    public DataSeeder(DonorRepository donorRepository,
                      NgoRepository ngoRepository,
                      DonationRepository donationRepository,
                      CollectionRequestRepository collectionRequestRepository) {
        this.donorRepository = donorRepository;
        this.ngoRepository = ngoRepository;
        this.donationRepository = donationRepository;
        this.collectionRequestRepository = collectionRequestRepository;
    }

    @Override
    public void run(String... args) {
        if (!seedDataEnabled || donorRepository.count() > 0 || ngoRepository.count() > 0) {
            return;
        }

        Donor donor1 = donorRepository.save(new Donor(
                "LNCT Central Hostel Mess",
                "Hostel",
                "mess@lnctcampus.edu",
                "+91 98260 11223",
                "Raisen Road, Kalchuri Nagar",
                "Bhopal"
        ));
        Donor donor2 = donorRepository.save(new Donor(
                "Courtyard Grand Kitchen",
                "Hotel",
                "kitchen@courtyardgrand.in",
                "+91 98930 44556",
                "DB Mall Square, Arera Hills",
                "Bhopal"
        ));
        Donor donor3 = donorRepository.save(new Donor(
                "Saffron Spice Bistro",
                "Restaurant",
                "manager@saffronspice.in",
                "+91 97550 77889",
                "MP Nagar Zone II",
                "Bhopal"
        ));

        NGO ngo1 = ngoRepository.save(new NGO(
                "Asha Annadaan Foundation",
                "NGO-MP-2021-441",
                "Meera Sharma",
                "pickup@ashaannadaan.org",
                "+91 94250 33112",
                "14 TT Nagar, New Market",
                "Bhopal",
                150.0
        ));
        NGO ngo2 = ngoRepository.save(new NGO(
                "Robin Hood Food Rescue",
                "NGO-MP-2020-118",
                "Rohan Verma",
                "dispatch@robinhoodrescue.org",
                "+91 93012 66445",
                "Kolar Road, Sector C",
                "Bhopal",
                220.0
        ));

        LocalDateTime now = LocalDateTime.now();

        Donation d1 = new Donation();
        d1.setDonor(donor1);
        d1.setFoodName("Steamed Rice, Dal Tadka & Chapati");
        d1.setFoodType("Cooked Meal");
        d1.setQuantityKg(28.5);
        d1.setServingsCount(75);
        d1.setPickupLocation("LNCT Hostel Block B Dining Hall, Raisen Road");
        d1.setExpiryTime(now.plusHours(5));
        d1.setDescription("Freshly prepared dinner surplus packed in insulated steel containers.");
        d1.setStatus(DonationStatus.AVAILABLE);

        Donation d2 = new Donation();
        d2.setDonor(donor2);
        d2.setFoodName("Assorted Veg Biryani & Raita");
        d2.setFoodType("Cooked Meal");
        d2.setQuantityKg(18.0);
        d2.setServingsCount(45);
        d2.setPickupLocation("Courtyard Grand Service Gate 2, Arera Hills");
        d2.setExpiryTime(now.plusHours(4));
        d2.setDescription("Unserved banquet buffet trays kept at food-safe warm temperature.");
        d2.setStatus(DonationStatus.REQUESTED);

        Donation d3 = new Donation();
        d3.setDonor(donor3);
        d3.setFoodName("Whole Wheat Bread Loaves & Croissants");
        d3.setFoodType("Bakery");
        d3.setQuantityKg(12.0);
        d3.setServingsCount(38);
        d3.setPickupLocation("Saffron Spice Counter, MP Nagar Zone II");
        d3.setExpiryTime(now.plusHours(14));
        d3.setDescription("Same-day baked surplus in sealed food-grade boxes.");
        d3.setStatus(DonationStatus.ACCEPTED);

        Donation d4 = new Donation();
        d4.setDonor(donor2);
        d4.setFoodName("Fresh Seasonal Fruit & Salad Packs");
        d4.setFoodType("Fruits & Vegetables");
        d4.setQuantityKg(22.0);
        d4.setServingsCount(60);
        d4.setPickupLocation("Courtyard Grand Service Gate 2, Arera Hills");
        d4.setExpiryTime(now.minusHours(1));
        d4.setDescription("Chilled fruit platters collected for evening shelter distribution.");
        d4.setStatus(DonationStatus.COLLECTED);

        donationRepository.saveAll(List.of(d1, d2, d3, d4));

        CollectionRequest r1 = new CollectionRequest();
        r1.setDonation(d2);
        r1.setNgo(ngo1);
        r1.setRequestedQuantityKg(18.0);
        r1.setPickupNotes("Volunteer van arriving in 30 mins with insulated crates.");
        r1.setStatus(RequestStatus.PENDING);

        CollectionRequest r2 = new CollectionRequest();
        r2.setDonation(d3);
        r2.setNgo(ngo2);
        r2.setRequestedQuantityKg(12.0);
        r2.setPickupNotes("Morning shelter breakfast route pickup.");
        r2.setStatus(RequestStatus.ACCEPTED);
        r2.setRespondedAt(now.minusMinutes(25));

        CollectionRequest r3 = new CollectionRequest();
        r3.setDonation(d4);
        r3.setNgo(ngo1);
        r3.setRequestedQuantityKg(22.0);
        r3.setPickupNotes("Collected and distributed to Shahpura Night Shelter.");
        r3.setStatus(RequestStatus.COLLECTED);
        r3.setRespondedAt(now.minusHours(3));
        r3.setCollectedAt(now.minusHours(2));

        collectionRequestRepository.saveAll(List.of(r1, r2, r3));
    }
}
