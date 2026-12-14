package com.kapil.timecapsule.business.service.impl;

import com.kapil.timecapsule.business.exception.ResourceNotFoundException;
import com.kapil.timecapsule.data.entity.Capsule;
import com.kapil.timecapsule.data.entity.User;
import com.kapil.timecapsule.data.repository.CapsuleRepository;
import com.kapil.timecapsule.data.repository.UserRepository;
import org.springframework.stereotype.Component;

/** Central business-tier entity lookup helper. It performs no authentication or authorization. */
@Component
class LookupService {
    private final UserRepository users;
    private final CapsuleRepository capsules;

    LookupService(UserRepository users, CapsuleRepository capsules) {
        this.users = users;
        this.capsules = capsules;
    }

    User user(Long id) {
        return users.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
    }

    Capsule capsule(Long id) {
        return capsules.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Capsule not found: " + id));
    }
}
