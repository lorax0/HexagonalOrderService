package com.franciszek.shop.api;

import com.franciszek.shop.support.PostgresContainerConfiguration;
import com.franciszek.shop.support.RequiresDocker;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@RequiresDocker
@Import(PostgresContainerConfiguration.class)
@ActiveProfiles("postgres")
class PostgresOrderApiTest extends OrderApiTest {}
