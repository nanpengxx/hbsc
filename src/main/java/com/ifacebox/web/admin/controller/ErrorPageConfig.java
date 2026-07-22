package com.ifacebox.web.admin.controller;


import org.springframework.boot.web.server.ErrorPage;
import org.springframework.boot.web.server.ErrorPageRegistrar;
import org.springframework.boot.web.server.ErrorPageRegistry;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

@Configuration
public class ErrorPageConfig implements ErrorPageRegistrar {
    @Override
    public void registerErrorPages(ErrorPageRegistry registry) {
        ErrorPage page404 = new ErrorPage(HttpStatus.NOT_FOUND, "/views/error/404.html");
        //ErrorPage page500 = new ErrorPage(HttpStatus.INTERNAL_SERVER_ERROR, "/views/error/500.html");
        registry.addErrorPages(page404);
    }
}
