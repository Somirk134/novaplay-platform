package com.novaplay.module.search.interfaces.admin;

import com.novaplay.common.pojo.Result;
import com.novaplay.module.search.api.dto.HotKeywordDTO;
import com.novaplay.module.search.api.dto.SearchOverviewDTO;
import com.novaplay.module.search.api.dto.UpsertSearchTagCommand;
import com.novaplay.module.search.application.command.DisableHotKeywordCommand;
import com.novaplay.module.search.application.command.PinHotKeywordCommand;
import com.novaplay.module.search.application.command.RebuildSearchIndexCommand;
import com.novaplay.module.search.application.query.GetSearchOverviewQuery;
import com.novaplay.module.search.application.query.HotKeywordQuery;
import com.novaplay.module.search.application.query.SearchIndexStatusQuery;
import com.novaplay.module.search.application.service.SearchAdminApplicationService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/admin/search")
@Profile("!standalone")
@RequiredArgsConstructor
public class SearchAdminController {
    private final SearchAdminApplicationService adminService;

    @GetMapping
    public Result<SearchOverviewDTO> overview() {
        return Result.success(adminService.statistics(new GetSearchOverviewQuery()));
    }

    @GetMapping("/statistics")
    public Result<SearchOverviewDTO> statistics() {
        return Result.success(adminService.statistics(new GetSearchOverviewQuery()));
    }

    @GetMapping("/hot")
    public Result<List<HotKeywordDTO>> hot(@RequestParam(defaultValue = "GLOBAL") String searchType,
                                           @RequestParam(defaultValue = "20") int limit) {
        HotKeywordQuery query = new HotKeywordQuery();
        query.setSearchType(searchType);
        query.setLimit(limit);
        return Result.success(adminService.listHotKeywords(query));
    }

    @PostMapping("/hot/{id}/pin")
    public Result<Void> pin(@PathVariable Long id) {
        PinHotKeywordCommand command = new PinHotKeywordCommand();
        command.setHotKeywordId(id);
        adminService.pinHotKeyword(command);
        return Result.success();
    }

    @PostMapping("/hot/{id}/disable")
    public Result<Void> disable(@PathVariable Long id) {
        DisableHotKeywordCommand command = new DisableHotKeywordCommand();
        command.setHotKeywordId(id);
        adminService.disableHotKeyword(command);
        return Result.success();
    }

    @GetMapping("/tag")
    public Result<List<Map<String, Object>>> tags() {
        List<Map<String, Object>> tags = adminService.listTags().stream().map(tag -> {
            Map<String, Object> item = new HashMap<>();
            item.put("id", tag.getId());
            item.put("tagCode", tag.getTagCode());
            item.put("tagName", tag.getTagName());
            item.put("status", tag.getStatus() == null ? null : tag.getStatus().name());
            return item;
        }).collect(Collectors.toList());
        return Result.success(tags);
    }

    @PostMapping("/tag")
    public Result<Long> upsertTag(@RequestBody UpsertSearchTagCommand command) {
        com.novaplay.module.search.application.command.UpsertSearchTagCommand appCmd =
                new com.novaplay.module.search.application.command.UpsertSearchTagCommand();
        appCmd.setTagCode(command.getTagCode());
        appCmd.setTagName(command.getTagName());
        appCmd.setStatus(command.getStatus());
        return Result.success(adminService.upsertTag(appCmd));
    }

    @PostMapping("/index/rebuild")
    public Result<Void> rebuild(@RequestParam(required = false) String indexName) {
        RebuildSearchIndexCommand command = new RebuildSearchIndexCommand();
        command.setIndexName(indexName);
        adminService.rebuildIndex(command);
        return Result.success();
    }

    @GetMapping("/index")
    public Result<Map<String, Object>> indexStatus(@RequestParam(required = false) String indexName) {
        SearchIndexStatusQuery query = new SearchIndexStatusQuery();
        query.setIndexName(indexName);
        return Result.success(adminService.indexStatus(query));
    }

    @GetMapping("/index/status")
    public Result<Map<String, Object>> indexStatusAlias(@RequestParam(required = false) String indexName) {
        return indexStatus(indexName);
    }
}
