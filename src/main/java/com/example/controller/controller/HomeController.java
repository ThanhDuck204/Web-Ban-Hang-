/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.example.controller.controller;


import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.ui.Model;
/**
 *
 * @author giapp
 */
@Controller
public class HomeController {
    @GetMapping("/")
    public String Hello(Model model) {
        model.addAttribute("message", "XIN CHAO TRUONG DAI HOC DAI HOC CONG NGHE TP HCM");
        return "home/home";
    }
}
