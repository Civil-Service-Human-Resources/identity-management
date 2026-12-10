package uk.gov.cshr.service.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uk.gov.cshr.client.identity.IIdentityAPIClient;
import uk.gov.cshr.exceptions.ResourceNotFoundException;
import uk.gov.cshr.identity.entity.Identity;
import uk.gov.cshr.identity.repository.IdentityRepository;

import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class IdentityService {

    private final IdentityRepository identityRepository;
    private final IIdentityAPIClient identityAPIClient;

    public IdentityService(IdentityRepository identityRepository, IIdentityAPIClient identityAPIClient) {
        this.identityRepository = identityRepository;
        this.identityAPIClient = identityAPIClient;
    }

    public Identity getIdentity(String uid) {
        return identityRepository.findFirstByUid(uid)
                .orElseThrow(ResourceNotFoundException::new);
    }

    public Identity updateLockStatus(String uid) {
        Identity identity = identityRepository.findFirstByUid(uid)
                .orElseThrow(ResourceNotFoundException::new);
        identity.setLocked(!identity.isLocked());
        return identityRepository.save(identity);
    }

    public void logoutUser() {
        identityAPIClient.logoutUser();
    }

    public Collection<Identity> getIdentitiesForDomains(Collection<String> domainsForOrganisations) {
        return domainsForOrganisations.stream().flatMap(d -> identityRepository.findAllByEmailLike(String.format("%%%s", d)).stream()).toList();
    }

    public Map<String, String> getUidToEmailMap(Set<String> uids) {
        return identityRepository.findAllByUidIn(uids)
                .stream().collect(Collectors.toMap(Identity::getUid, Identity::getEmail));
    }
}
