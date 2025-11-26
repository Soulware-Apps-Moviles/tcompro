package com.soulware.tcompro.iam.domain.services;

import com.soulware.tcompro.iam.domain.model.queries.GetByAuthIdAndRoleQuery;
import com.soulware.tcompro.iam.interfaces.rest.resources.ProfileResource;

import java.util.Optional;

public interface ProfileQueryService {

    Optional<ProfileResource> handle(GetByAuthIdAndRoleQuery query);

}
