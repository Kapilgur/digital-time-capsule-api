package com.kapil.timecapsule.business.service.impl;

import com.kapil.timecapsule.business.dto.UserDtos.Request;
import com.kapil.timecapsule.business.dto.UserDtos.Response;
import com.kapil.timecapsule.business.exception.BusinessException;
import com.kapil.timecapsule.business.service.UserService;
import com.kapil.timecapsule.data.entity.User;
import com.kapil.timecapsule.data.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {
    private final UserRepository users;
    private final LookupService lookup;

    public UserServiceImpl(UserRepository users, LookupService lookup) {
        this.users = users;
        this.lookup = lookup;
    }

    @Override @Transactional
    public Response create(Request request) {
        String email = request.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw new BusinessException("Email already exists");
        User user = users.save(User.builder().name(request.name().trim()).email(email).build());
        return UserMapper.response(user);
    }

    @Override public List<Response> list() {
        return users.findAll().stream().map(UserMapper::response).toList();
    }

    @Override public Response get(Long id) { return UserMapper.response(lookup.user(id)); }

    @Override @Transactional
    public Response update(Long id, Request request) {
        User user = lookup.user(id);
        String email = request.email().trim().toLowerCase();
        users.findByEmailIgnoreCase(email).filter(other -> !other.getId().equals(id))
                .ifPresent(other -> { throw new BusinessException("Email already exists"); });
        user.setName(request.name().trim());
        user.setEmail(email);
        return UserMapper.response(user);
    }

    @Override @Transactional
    public Response setActive(Long id, boolean active) {
        User user = lookup.user(id);
        user.setActive(active);
        return UserMapper.response(user);
    }

    @Override @Transactional
    public void delete(Long id) {
        User user = lookup.user(id);
        try {
            users.delete(user);
            users.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new BusinessException("User is referenced by capsules, content, memberships, approvals, or notifications and cannot be deleted");
        }
    }
}
