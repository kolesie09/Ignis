package com.ignis.API.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ignis.API.dto.response.BoardResponse;
import com.ignis.API.service.DepartureResponseService;


@RestController
@RequestMapping("/api/public/board")
public class PublicBoardController {

    private final DepartureResponseService departureResponseService;

    public PublicBoardController(DepartureResponseService departureResponseService){
        this.departureResponseService = departureResponseService;
    }

    @GetMapping("/{boardToken}")
    public ResponseEntity<BoardResponse> getBoard(@PathVariable String boardToken) {
        return ResponseEntity.ok(departureResponseService.getBoard(boardToken));
    }
    
    
}
