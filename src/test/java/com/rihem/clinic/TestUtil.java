package com.rihem.clinic;

import com.rihem.clinic.model.*;
import java.lang.reflect.Field;

// Small helpers for the tests.
public class TestUtil {

    private TestUtil() {}

    // Writes a private field: the ids (normally set by the database)
    // and the @Inject / @PersistenceContext fields (normally set by WildFly).
    public static void set(Object target, String field, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(field);
            f.setAccessible(true);
            f.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    public static User user(String username, Role role) {
        User u = new User();
        u.setUsername(username);
        u.setPasswordHash("x");
        u.setFullName(username);
        u.setRole(role);
        u.setStatus(UserStatus.ACTIVE);
        return u;
    }

    public static Doctor doctor(User user, Specialty specialty, int minutes) {
        Doctor d = new Doctor();
        d.setUser(user);
        d.setSpecialty(specialty);
        d.setConsultationMinutes(minutes);
        return d;
    }
}
