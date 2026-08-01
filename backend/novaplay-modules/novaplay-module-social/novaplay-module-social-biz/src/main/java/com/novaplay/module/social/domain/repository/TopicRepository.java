package com.novaplay.module.social.domain.repository;

import com.novaplay.module.social.domain.model.*;
import java.util.*;

public interface TopicRepository {

    Optional<Topic> findById(Long id);
    Optional<Topic> findByCode(String topicCode);
    boolean existsByCode(String topicCode);
    List<Topic> findHot(int limit);
    List<Topic> findByStatus(String status, int offset, int limit);
    long countByStatus(String status);
    Topic save(Topic topic);
    void update(Topic topic);

}
