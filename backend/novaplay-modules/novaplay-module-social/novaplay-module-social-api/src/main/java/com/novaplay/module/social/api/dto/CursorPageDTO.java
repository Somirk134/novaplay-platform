package com.novaplay.module.social.api.dto;

import lombok.Data;
import java.io.Serial;
import java.io.Serializable;

@Data
public class CursorPageDTO implements Serializable {
    @Serial private static final long serialVersionUID = 1L;
    private java.util.List<FeedItemDTO> items;
    private String nextCursor;
    private Boolean hasMore;
}
