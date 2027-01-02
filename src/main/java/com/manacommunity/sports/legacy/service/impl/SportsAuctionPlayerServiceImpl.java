package com.manacommunity.sports.legacy.service.impl;

import com.manacommunity.sports.legacy.model.SportsAuctionPlayer;
import com.manacommunity.sports.legacy.repository.SportsAuctionPlayerRepository;
import com.manacommunity.sports.legacy.service.SportsAuctionPlayerService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class SportsAuctionPlayerServiceImpl implements SportsAuctionPlayerService {

    private final SportsAuctionPlayerRepository auctionPlayerRepository;

    @Override
    public SportsAuctionPlayer savePlayer(SportsAuctionPlayer player) {
        return auctionPlayerRepository.save(player);
    }
}