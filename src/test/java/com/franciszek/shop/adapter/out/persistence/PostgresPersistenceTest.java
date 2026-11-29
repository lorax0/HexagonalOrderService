package com.franciszek.shop.adapter.out.persistence;

import com.franciszek.shop.support.PostgresContainerConfiguration;
import com.franciszek.shop.support.RequiresDocker;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

@RequiresDocker
@ActiveProfiles("postgres")
@Import(PostgresContainerConfiguration.class)
class PostgresPersistenceTest extends JpaPersistenceContract {}
