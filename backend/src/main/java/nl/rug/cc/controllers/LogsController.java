package nl.rug.cc.controllers;

import nl.rug.cc.dtos.LogMessageResponse;
import nl.rug.cc.dtos.LogMetaDataResponse;
import nl.rug.cc.managers.LogsManager;
import nl.rug.cc.managers.LogsMetadataManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/logs")
public class LogsController {

    private final LogsManager logsManager;
    private final LogsMetadataManager logsMetadataManager;

    @Autowired
    public LogsController(
            LogsManager logsManager,
            LogsMetadataManager logsMetadataManager
    ) {
        this.logsManager = logsManager;
        this.logsMetadataManager = logsMetadataManager;
    }

    @GetMapping("/")
    public List<LogMetaDataResponse> listAllIds() {
        return logsMetadataManager.listAllIds();
    }

    @GetMapping("/{id}")
    public LogMessageResponse getMessage(
            @PathVariable
            UUID id
    ) {
        return logsManager.getMessage(id);
    }
}

