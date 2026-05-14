package com.circleguard.identity.service;

import com.circleguard.identity.model.IdentityMapping;
import com.circleguard.identity.repository.IdentityMappingRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IdentityVaultServiceUnitTest {

    @Mock
    private IdentityMappingRepository repository;

    @InjectMocks
    private IdentityVaultService service;

    @Test
    @Tag("unit")
    void getOrCreateAnonymousId_ShouldReuseExistingMapping() {
        ReflectionTestUtils.setField(service, "hashSalt", "test-salt");
        UUID expectedId = UUID.randomUUID();
        IdentityMapping mapping = IdentityMapping.builder()
                .anonymousId(expectedId)
                .identityHash("hash")
                .realIdentity("student@circleguard.edu")
                .salt("salt")
                .build();
        when(repository.findByIdentityHash(org.mockito.ArgumentMatchers.anyString()))
                .thenReturn(Optional.of(mapping));

        UUID result = service.getOrCreateAnonymousId("student@circleguard.edu");

        assertEquals(expectedId, result);
    }

    @Test
    @Tag("unit")
    void resolveRealIdentity_ShouldThrowNotFoundWhenMissing() {
        UUID anonymousId = UUID.randomUUID();
        when(repository.findById(anonymousId)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> service.resolveRealIdentity(anonymousId));
        verify(repository).findById(anonymousId);
    }
}
