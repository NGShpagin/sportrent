package ru.saschoolsport.promocode.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.saschoolsport.promocode.service.PromocodeService;

@RestController
@RequestMapping("/")
@RequiredArgsConstructor
public class PromocodeController {

    private final PromocodeService promocodeService;
}
