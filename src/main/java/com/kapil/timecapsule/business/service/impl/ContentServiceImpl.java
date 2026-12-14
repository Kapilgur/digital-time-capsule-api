package com.kapil.timecapsule.business.service.impl;

import com.kapil.timecapsule.business.dto.ContentDtos.*;
import com.kapil.timecapsule.business.exception.*;
import com.kapil.timecapsule.business.service.ContentService;
import com.kapil.timecapsule.data.entity.*;
import com.kapil.timecapsule.data.entity.Enums.CapsuleStatus;
import com.kapil.timecapsule.data.repository.CapsuleContentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ContentServiceImpl implements ContentService {
    private final CapsuleContentRepository contents;
    private final LookupService lookup;
    private final AuditService audit;

    public ContentServiceImpl(CapsuleContentRepository contents, LookupService lookup, AuditService audit) {
        this.contents = contents;
        this.lookup = lookup;
        this.audit = audit;
    }

    @Override @Transactional
    public Response add(Long capsuleId, CreateRequest request) {
        Capsule capsule = editable(capsuleId);
        User creator = lookup.user(request.createdByUserId());
        CapsuleContent content = contents.save(CapsuleContent.builder()
                .capsule(capsule).createdBy(creator).type(request.type())
                .title(request.title().trim()).body(request.body()).build());
        audit.log(capsule, creator, "CONTENT_ADDED", "Content #" + content.getId() + " added");
        return map(content);
    }

    @Override public List<Response> list(Long capsuleId) {
        Capsule capsule = visible(capsuleId);
        return contents.findByCapsuleIdOrderByCreatedAtAsc(capsule.getId()).stream()
                .filter(content -> !content.isHidden()).map(this::map).toList();
    }

    @Override public Response get(Long capsuleId, Long id) {
        visible(capsuleId);
        CapsuleContent content = content(capsuleId, id);
        if (content.isHidden()) throw new ResourceNotFoundException("Content not found");
        return map(content);
    }

    @Override @Transactional
    public Response update(Long capsuleId, Long id, UpdateRequest request) {
        Capsule capsule = editable(capsuleId);
        CapsuleContent content = content(capsuleId, id);
        content.setType(request.type());
        content.setTitle(request.title().trim());
        content.setBody(request.body());
        audit.log(capsule, content.getCreatedBy(), "CONTENT_UPDATED", "Content #" + id + " updated");
        return map(content);
    }

    @Override @Transactional
    public void delete(Long capsuleId, Long id) {
        Capsule capsule = editable(capsuleId);
        CapsuleContent content = content(capsuleId, id);
        contents.delete(content);
        audit.log(capsule, content.getCreatedBy(), "CONTENT_DELETED", "Content #" + id + " deleted");
    }

    @Override @Transactional
    public Response hide(Long capsuleId, Long id) {
        editable(capsuleId);
        CapsuleContent content = content(capsuleId, id);
        content.setHidden(true);
        return map(content);
    }

    @Override @Transactional
    public Response restore(Long capsuleId, Long id) {
        editable(capsuleId);
        CapsuleContent content = content(capsuleId, id);
        content.setHidden(false);
        return map(content);
    }

    private Capsule editable(Long id) {
        Capsule capsule = lookup.capsule(id);
        if (capsule.getStatus() != CapsuleStatus.DRAFT) throw new BusinessException("Only a DRAFT capsule can be modified");
        return capsule;
    }

    private Capsule visible(Long id) {
        Capsule capsule = lookup.capsule(id);
        if (capsule.getStatus() == CapsuleStatus.LOCKED) throw new BusinessException("Capsule contents remain hidden while the capsule is LOCKED");
        return capsule;
    }

    private CapsuleContent content(Long capsuleId, Long id) {
        CapsuleContent content = contents.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Content not found"));
        if (!content.getCapsule().getId().equals(capsuleId)) throw new ResourceNotFoundException("Content not found in this capsule");
        return content;
    }

    private Response map(CapsuleContent content) {
        return new Response(content.getId(), content.getCapsule().getId(), content.getType(), content.getTitle(),
                content.getBody(), content.isHidden(), UserMapper.summary(content.getCreatedBy()),
                content.getCreatedAt(), content.getUpdatedAt());
    }
}
