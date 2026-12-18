package com.example.shop;

import java.util.HashMap;
import java.util.Map;
import org.apache.commons.beanutils.BeanUtils;

/** Round 2: makes commons-beanutils reachable with user input. */
final class ProfileBinder {
    private ProfileBinder() {}

    public static class Profile {
        private String name = "";
        private String city = "";

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        @Override public String toString() { return name + " (" + city + ")"; }
    }

    /** Input looks like {@code name:Asha,city:Surat}. */
    static Profile bind(String data) throws Exception {
        Map<String, String> values = new HashMap<>();
        for (String pair : data.split(",")) {
            String[] parts = pair.split(":", 2);
            if (parts.length == 2) {
                values.put(parts[0], parts[1]);
            }
        }
        Profile profile = new Profile();
        BeanUtils.populate(profile, values);
        return profile;
    }
}
