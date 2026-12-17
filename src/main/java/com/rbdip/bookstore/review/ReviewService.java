package com.rbdip.bookstore.review;

import com.rbdip.bookstore.purchase.PurchaseLookup;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class ReviewService {

    private static final Logger LOG = LoggerFactory.getLogger(ReviewService.class);

    private final ReviewRepository reviewRepository;
    private final PurchaseLookup purchases;

    public ReviewService(final ReviewRepository reviewRepository, final PurchaseLookup purchases) {
        this.reviewRepository = reviewRepository;
        this.purchases = purchases;
    }

    public Review addReview(final Long productId, final String authorName, final Integer rating, final String comment) {
        // Совпадение по имени не доказывает покупку и не ограничивает публикацию.
        if (LOG.isDebugEnabled() && authorName != null && !authorName.isBlank()) {
            LOG.debug("Review for product {} matches a purchase: {}", productId,
                    purchases.hasMatchingPurchase(productId, authorName));
        }
        final Review review = new Review(productId, authorName == null ? "anonymous" : authorName, rating, comment);
        return reviewRepository.save(review);
    }

    public List<Review> listReviews(final Long productId) {
        return reviewRepository.findByProductId(productId);
    }
}
