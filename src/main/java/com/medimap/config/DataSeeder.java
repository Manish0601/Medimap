package com.medimap.config;

import com.medimap.entity.*;
import com.medimap.repository.*;
import com.medimap.service.AuthService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * First start on an empty database: loads sample pharmacies, medicines, stock, notifications and demo accounts.
 *   user@medimap.com / User@123   admin@medimap.com / Admin@123   owner@medimap.com / Owner@123
 */
@Component
public class DataSeeder implements CommandLineRunner {
    private final PharmacyRepository pharmacies;
    private final MedicineRepository medicines;
    private final StockRepository stocks;
    private final UserRepository users;
    private final NotificationRepository notifications;
    private final AuthService auth;

    public DataSeeder(PharmacyRepository p, MedicineRepository m, StockRepository s, UserRepository u,
                      NotificationRepository n, AuthService auth) {
        this.pharmacies = p; this.medicines = m; this.stocks = s; this.users = u; this.notifications = n; this.auth = auth;
    }

    @Override
    public void run(String... args) {
        if (pharmacies.count() > 0) return;

        List<Pharmacy> ph = pharmacies.saveAll(List.of(
            new Pharmacy("Apollo Pharmacy MG Road", "12 MG Road, Bengaluru", "080-4000-1111", "Open 24×7", 12.9756, 77.6068),
            new Pharmacy("MedPlus Indiranagar", "100 Feet Rd, Indiranagar", "080-4000-2222", "Open · 8 AM – 11 PM", 12.9784, 77.6408),
            new Pharmacy("Wellness Forever Koramangala", "5th Block, Koramangala", "080-4000-3333", "Open · 9 AM – 10 PM", 12.9352, 77.6245),
            new Pharmacy("Sri Sai Medicals", "Jayanagar 4th Block", "080-4000-4444", "Open · 8 AM – 10 PM", 12.9250, 77.5938),
            new Pharmacy("HealthFirst Pharmacy", "Malleshwaram 8th Cross", "080-4000-5555", "Open · 7 AM – 9 PM", 13.0035, 77.5646),
            new Pharmacy("City Care Chemist", "Whitefield Main Rd", "080-4000-6666", "Open 24×7", 12.9698, 77.7500),
            new Pharmacy("Shanti Medical Store", "Basavanagudi, Bull Temple Rd", "080-4000-7777", "Open · 8 AM – 9 PM", 12.9417, 77.5750),
            new Pharmacy("Cure Plus HSR", "HSR Layout Sector 2", "080-4000-8888", "Open · 9 AM – 11 PM", 12.9116, 77.6474)));

        Pharmacy p1 = new Pharmacy("Green Cross Chemist", "Hebbal Main Rd", "080-4000-9001", "Open · 9 AM – 9 PM", 13.0358, 77.5970);
        Pharmacy p2 = new Pharmacy("NewLife Pharmacy", "Yelahanka New Town", "080-4000-9002", "Open · 8 AM – 10 PM", 13.1007, 77.5963);
        p1.setApproved(false); p2.setApproved(false);
        pharmacies.saveAll(List.of(p1, p2));

        String[][] med = {
            {"Paracetamol 500mg", "Pain & fever", "Paracetamol 500 mg", "Relieves fever, headache and mild pain", "1 tablet every 4–6 hours, or as advised by your doctor"},
            {"Ibuprofen 400mg", "Pain & fever", "Ibuprofen 400 mg", "Pain, inflammation and fever", "1 tablet after food, up to 3 times a day"},
            {"Amoxicillin 500mg", "Antibiotic", "Amoxicillin 500 mg", "Bacterial infections", "1 capsule every 8 hours, as prescribed"},
            {"Azithromycin 500mg", "Antibiotic", "Azithromycin 500 mg", "Throat, chest and skin infections", "1 tablet once daily for 3–5 days"},
            {"Cetirizine 10mg", "Allergy", "Cetirizine 10 mg", "Sneezing, runny nose and itchy eyes", "1 tablet at night"},
            {"Pantoprazole 40mg", "Acidity", "Pantoprazole 40 mg", "Acid reflux and gastric ulcers", "1 tablet before breakfast"},
            {"Metformin 500mg", "Diabetes", "Metformin 500 mg", "Type 2 diabetes", "1 tablet with meals, as prescribed"},
            {"Amlodipine 5mg", "Blood pressure", "Amlodipine 5 mg", "High blood pressure", "1 tablet once daily"},
            {"ORS Sachet", "Hydration", "Oral rehydration salts", "Dehydration from diarrhoea or heat", "Dissolve 1 sachet in 1 litre of water"},
            {"Vitamin D3 60K", "Supplement", "Cholecalciferol 60000 IU", "Vitamin D deficiency", "1 capsule once a week"},
            {"Salbutamol Inhaler", "Asthma", "Salbutamol 100 mcg", "Asthma and wheezing relief", "1–2 puffs when needed"},
            {"Paracetamol 650mg", "Pain & fever", "Paracetamol 650 mg", "High-strength pain relief and fever reducer", "1 tablet every 6 hours, maximum 4 a day"}};
        List<Medicine> md = medicines.saveAll(java.util.Arrays.stream(med).map(a -> new Medicine(a[0], a[1], a[2], a[3], a[4])).toList());

        // quantity 0 = pharmacy knows the medicine but is out of stock; under 20 = low stock
        int[][] qty = {
            {120, 40, 25, 0, 60, 35, 50, 30, 80, 20, 8, 200},
            {90, 0, 18, 12, 45, 0, 22, 0, 60, 15, 0, 150},
            {0, 55, 0, 9, 70, 40, 0, 25, 35, 0, 12, 90},
            {60, 30, 20, 0, 0, 28, 44, 18, 0, 25, 0, 110},
            {75, 0, 0, 14, 38, 0, 30, 22, 50, 0, 6, 0},
            {140, 65, 30, 20, 80, 55, 60, 40, 100, 45, 15, 220},
            {30, 0, 12, 0, 25, 0, 18, 0, 20, 0, 0, 60},
            {0, 22, 15, 10, 0, 33, 0, 14, 40, 18, 9, 75}};
        for (int i = 0; i < ph.size(); i++)
            for (int j = 0; j < md.size(); j++)
                stocks.save(new Stock(ph.get(i), md.get(j), qty[i][j], BigDecimal.valueOf(15 + (j * 23 + i * 7) % 160)));

        // demo accounts
        user("Manish", "user@medimap.com", "User@123", Role.USER, null, 12, 0);
        user("Admin", "admin@medimap.com", "Admin@123", Role.ADMIN, null, 0, 0);
        User owner = user("Apollo Owner", "owner@medimap.com", "Owner@123", Role.PHARMACY, ph.get(0).getId(), 0, 0);

        // sample users spread over the last 6 months so the admin growth chart has data
        for (int i = 0; i < 24; i++)
            user("Sample User " + (i + 1), "sample" + (i + 1) + "@example.com", "Sample@123", Role.USER, null, 0, 150 - i * 6);

        User demo = users.findByEmailIgnoreCase("user@medimap.com").orElseThrow();
        note(demo.getId(), "SUCCESS", "Paracetamol is now available at Apollo Pharmacy MG Road.", 2);
        note(demo.getId(), "WARN", "Stock update: Amoxicillin is running low.", 5);
        note(demo.getId(), "PROMO", "Flat 10% off on selected medicines at MedPlus Indiranagar.", 24);
        note(owner.getId(), "WARN", "Stock update: Salbutamol Inhaler is running low.", 3);
    }

    private User user(String name, String email, String pw, Role role, Long pharmacyId, int searches, int daysAgo) {
        User u = new User();
        u.setFullName(name); u.setEmail(email); u.setPasswordHash(auth.hash(pw)); u.setRole(role);
        u.setPharmacyId(pharmacyId); u.setSearchCount(searches);
        u.setCreatedAt(LocalDateTime.now().minusDays(daysAgo));
        return users.save(u);
    }

    private void note(Long userId, String type, String msg, int hoursAgo) {
        Notification n = new Notification();
        n.setUserId(userId); n.setType(type); n.setMessage(msg); n.setCreatedAt(java.time.Instant.now().minus(java.time.Duration.ofHours(hoursAgo)));
        notifications.save(n);
    }
}
