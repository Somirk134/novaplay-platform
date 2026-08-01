package com.novaplay.module.social.domain.repository;

import com.novaplay.module.social.domain.model.*;
import java.util.*;

public interface TopicRelationRepository {

    void replaceRelations(Long postId, List<Long> topicIds);
    List<Long> findTopicIdsByPost(Long postId);
    List<Long> findPostIdsByTopic(Long topicId, int offset, int limit);
    long countPostsByTopic(Long topicId);

}
