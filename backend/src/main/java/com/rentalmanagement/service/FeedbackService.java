package com.rentalmanagement.service;

import com.rentalmanagement.dto.request.FeedbackRequest;
import com.rentalmanagement.dto.response.FeedbackResponse;
import com.rentalmanagement.dto.response.PageResponse;

public interface FeedbackService {
    FeedbackResponse create(FeedbackRequest request);
    PageResponse<FeedbackResponse> getByAsset(Long assetId, int page, int size);
    void delete(Long id);
}
