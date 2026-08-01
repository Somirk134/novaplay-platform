package com.novaplay.module.social.domain.repository;

import com.novaplay.module.social.domain.model.*;
import java.util.*;

public interface PostRepository {

    Optional<Post> findById(Long id);
    List<Post> findByAuthor(Long authorId, String status, int offset, int limit);
    long countByAuthor(Long authorId, String status);
    List<Post> findPublished(Long topicId, String visibility, int offset, int limit);
    long countPublished(Long topicId, String visibility);
    Post save(Post post);
    void update(Post post);

}
