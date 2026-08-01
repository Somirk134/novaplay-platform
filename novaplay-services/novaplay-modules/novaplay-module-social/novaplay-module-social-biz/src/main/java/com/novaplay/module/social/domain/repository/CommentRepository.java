package com.novaplay.module.social.domain.repository;

import com.novaplay.module.social.domain.model.*;
import java.util.*;

public interface CommentRepository {

    Optional<Comment> findById(Long id);
    List<Comment> findByPost(Long postId, int offset, int limit);
    long countByPost(Long postId);
    long countAll();
    Comment save(Comment comment);
    void update(Comment comment);

}
