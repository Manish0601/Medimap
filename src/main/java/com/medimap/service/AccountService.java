package com.medimap.service;

import com.medimap.entity.*;
import com.medimap.exception.ApiException;
import com.medimap.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;

/** Per-user features: notifications, saved medicines, dashboard counters. */
@Service
@Transactional
public class AccountService {
    private final UserRepository users;
    private final NotificationRepository notifications;
    private final SavedMedicineRepository saved;
    private final MedicineRepository medicines;

    public AccountService(UserRepository users, NotificationRepository notifications,
                          SavedMedicineRepository saved, MedicineRepository medicines) {
        this.users = users; this.notifications = notifications; this.saved = saved; this.medicines = medicines;
    }

    public void notify(Long userId, String type, String message) {
        Notification n = new Notification();
        n.setUserId(userId); n.setType(type); n.setMessage(message);
        notifications.save(n);
    }

    /** Tell everyone who saved this medicine that a pharmacy now has it. */
    public void notifySavers(Medicine m, Pharmacy p) {
        saved.findByMedicineId(m.getId()).forEach(s -> notify(s.getUserId(), "SUCCESS", m.getName() + " is now available at " + p.getName() + "."));
    }

    /** Tell the pharmacy's owner that stock is running low. */
    public void notifyOwners(Pharmacy p, Medicine m) {
        users.findByPharmacyId(p.getId()).forEach(u -> notify(u.getId(), "WARN", "Stock update: " + m.getName() + " is running low."));
    }

    public void countSearch(Long userId) {
        users.findById(userId).ifPresent(u -> u.setSearchCount(u.getSearchCount() + 1));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> dashboard(Long userId) {
        User u = users.findById(userId).orElseThrow();
        return Map.of("fullName", u.getFullName(), "searches", u.getSearchCount(),
                "unread", notifications.countByUserIdAndSeenFalse(userId));
    }

    @Transactional(readOnly = true)
    public List<Notification> notificationsFor(Long userId) { return notifications.findByUserIdOrderByCreatedAtDesc(userId); }

    public void markAllRead(Long userId) {
        List<Notification> list = notifications.findByUserIdOrderByCreatedAtDesc(userId);
        list.forEach(n -> n.setSeen(true));
    }

    @Transactional(readOnly = true)
    public List<Long> savedIds(Long userId) { return saved.findByUserId(userId).stream().map(SavedMedicine::getMedicineId).toList(); }

    public void save(Long userId, Long medicineId) {
        if (!medicines.existsById(medicineId)) throw new ApiException(HttpStatus.NOT_FOUND, "Medicine not found");
        if (!saved.existsByUserIdAndMedicineId(userId, medicineId)) saved.save(new SavedMedicine(userId, medicineId));
    }

    public void unsave(Long userId, Long medicineId) { saved.deleteByUserIdAndMedicineId(userId, medicineId); }
}
