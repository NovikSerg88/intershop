package com.novik.intershop.service;

import reactor.core.publisher.Mono;

public interface OAuth2Service {
    Mono<String> getTokenValue();
}
