package com.soulware.tcompro.iam.application.internal;

import com.soulware.tcompro.iam.domain.model.aggregates.Profile;
import com.soulware.tcompro.iam.domain.model.queries.GetByAuthIdAndRoleQuery;
import com.soulware.tcompro.iam.domain.model.valueobjects.AuthId;
import com.soulware.tcompro.iam.domain.model.valueobjects.Roles;
import com.soulware.tcompro.iam.domain.services.ProfileQueryService;
import com.soulware.tcompro.iam.interfaces.rest.assemblers.ProfileResourceFromEntityAssembler;
import com.soulware.tcompro.iam.interfaces.rest.resources.ProfileResource;
import com.soulware.tcompro.shared.domain.model.valueobjects.ShopId;
import com.soulware.tcompro.sharedkernel.customer.infrastructure.persistence.jpa.repositories.CustomerRepository;
import com.soulware.tcompro.shop.domain.model.aggregates.Owner;
import com.soulware.tcompro.shop.domain.model.aggregates.Shop;
import com.soulware.tcompro.shop.infrastructure.persistence.jpa.repositories.OwnerRepository;
import com.soulware.tcompro.shop.infrastructure.persistence.jpa.repositories.ShopRepository;
import com.soulware.tcompro.shop.infrastructure.persistence.jpa.repositories.ShopkeeperRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class ProfileQueryServiceImpl implements ProfileQueryService {
    private final CustomerRepository customerRepository;
    private final ShopkeeperRepository shopkeeperRepository;
    private final OwnerRepository ownerRepository;
    // Blame the need of using this on terrible table design
    private final ShopRepository shopRepository;

    ProfileQueryServiceImpl(
            CustomerRepository customerRepository,
            ShopkeeperRepository shopkeeperRepository,
            OwnerRepository ownerRepository,
            ShopRepository shopRepository
    ) {
        this.customerRepository = customerRepository;
        this.shopkeeperRepository = shopkeeperRepository;
        this.ownerRepository = ownerRepository;
        this.shopRepository = shopRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<ProfileResource> handle(GetByAuthIdAndRoleQuery query) {
        AuthId authId = new AuthId(query.authId());
        Roles roleName = query.role();

        return switch (roleName) {
            case CUSTOMER -> customerRepository.findByAuthId(authId)
                    .map(ProfileResourceFromEntityAssembler::toResourceFromEntity);

            case SHOPKEEPER -> shopkeeperRepository.findByAuthId(authId)
                    .map(ProfileResourceFromEntityAssembler::toResourceFromEntity);

            case SHOP_OWNER -> ownerRepository.findByAuthId(authId)
                    .flatMap(profile -> {
                        Optional<Shop> shopOptional = shopRepository.findByOwner(((Owner) profile).getId());
                        ShopId shopId = shopOptional
                                .map(Shop::getId)
                                .orElse(null);

                        return Optional.of(ProfileResourceFromEntityAssembler.toResourceFromOwnerEntity((Owner) profile, shopId));
                    });
        };
    }
}