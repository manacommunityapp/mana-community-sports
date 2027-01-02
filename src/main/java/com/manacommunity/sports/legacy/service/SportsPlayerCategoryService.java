package com.manacommunity.sports.legacy.service;

import com.manacommunity.sports.legacy.dto.SportsPlayerCategoryRequest;
import com.manacommunity.sports.legacy.model.SportsPlayerCategory;
import com.manacommunity.common.user.model.AppUser;
import java.util.List;

public interface SportsPlayerCategoryService {
    List<SportsPlayerCategory> getCategories(AppUser user);
    SportsPlayerCategory createCategory(SportsPlayerCategoryRequest req);
    SportsPlayerCategory updateCategory(Long id, SportsPlayerCategoryRequest req);
    void deleteCategory(Long id);
}
