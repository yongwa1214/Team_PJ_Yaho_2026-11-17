package com.example.yaho.application.menu;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MemoService {
    private final MenuRepository menuRepository;
}
