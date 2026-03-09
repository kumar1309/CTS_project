package com.cts.promoengine.modules.campaign.service;

import com.cts.promoengine.modules.campaign.dto.CampaignDtos;
import com.cts.promoengine.modules.campaign.entity.Campaign;
import com.cts.promoengine.modules.campaign.entity.Segment;
import com.cts.promoengine.modules.campaign.repository.CampaignRepository;
import com.cts.promoengine.modules.campaign.repository.SegmentRepository;
import com.cts.promoengine.modules.identity.entity.User;
import com.cts.promoengine.modules.identity.repository.UserRepository;
import com.cts.promoengine.modules.notification.service.NotificationService;
import com.cts.promoengine.security.Role;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final SegmentRepository segmentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;

    public Campaign createCampaign(CampaignDtos.CreateCampaignRequest request) {
        Campaign campaign = Campaign.builder()
                .name(request.name())
                .description(request.description())
                .channel(request.channel())
                .startDate(request.startDate())
                .endDate(request.endDate())
                .status("PENDING")
                .build();

        Campaign saved = campaignRepository.save(campaign);

        String criteriaJson = """
                {"ageRange":{"min":%d,"max":%d}}
                """.formatted(request.minAge(), request.maxAge());

        Segment segment = Segment.builder()
                .name(saved.getName() + " age-segment")
                .criteriaJson(criteriaJson)
                .build();
        segmentRepository.save(segment);

        List<User> storeManagers = userRepository.findByRole(Role.STORE_MANAGER);
        for (User sm : storeManagers) {
            notificationService.notify(sm, "Campaign",
                    "New campaign \"" + saved.getName() + "\" requires approval");
        }
        log.info("Campaign {} created for age {}-{}", saved.getName(), request.minAge(), request.maxAge());
        return saved;
    }

    public List<Campaign> pendingCampaigns() {
        return campaignRepository.findAll();
    }
}

