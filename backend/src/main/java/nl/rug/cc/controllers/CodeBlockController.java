package nl.rug.cc.controllers;

import jakarta.validation.Valid;
import nl.rug.cc.dtos.CodeBlockRequest;
import nl.rug.cc.dtos.CodeBlockResponse;
import nl.rug.cc.managers.CodeBlockManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/")
public class CodeBlockController {
    private final CodeBlockManager codeBlockManager;

    @Autowired
    public CodeBlockController(
            CodeBlockManager codeBlockManager
    ) {
        this.codeBlockManager = codeBlockManager;
    }

    @PostMapping("/execute")
    public CodeBlockResponse send(
            @Valid @RequestBody CodeBlockRequest dto
    ) {
        return codeBlockManager.execNewCodeBlock(dto);
    }
}
