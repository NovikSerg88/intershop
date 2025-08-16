package com.novik.intershop.service;

import reactor.core.publisher.Mono;

public interface SecurityService {

    Mono<Long> getCurrentUserId();
}
