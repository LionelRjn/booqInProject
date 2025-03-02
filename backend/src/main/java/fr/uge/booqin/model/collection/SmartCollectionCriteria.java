package fr.uge.booqin.model.collection;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.hibernate.validator.constraints.Range;
import org.springframework.validation.BindingResult;

import static fr.uge.booqin.hibernate.entity.book.Author.MAX_AUTHOR_NAME_LENGTH;
import static fr.uge.booqin.hibernate.entity.book.Book.*;

public record SmartCollectionCriteria(
        @NotBlank(message = "{bookcollection.title.required}")
        String collectionName,
          @Size(max = MAX_TITLE_LENGTH, message = "{bookInfos.name.length}")
          String title,
          @Size(max = MAX_AUTHOR_NAME_LENGTH, message = "{bookInfos.author.length}")
          String authorName,
          @Range(min = MIN_PUBLISHED_YEAR, max = MAX_PUBLISHED_YEAR, message = "{bookInfos.publishedYear.range}")
          Integer publishedBefore,
          @Range(min = MIN_PUBLISHED_YEAR, max = MAX_PUBLISHED_YEAR, message = "{bookInfos.publishedYear.range}")
          Integer publishedAfter,
          @Size(max = MAX_PUBLISHER_LENGTH, message = "{bookInfos.publisher.length}")
          String publisher,
          String category) {

    private boolean isTitleCriterionValid() {
        return title != null && !title.isBlank();
    }
    private boolean isAuthorNameCriterionValid() {
        return authorName != null && !authorName.isBlank();
    }
    private boolean isPublisherCriterionValid() {
        return publisher != null && !publisher.isBlank();
    }
    private boolean isCategoriesNameCriterionValid() {
        return category != null && !category.isBlank();
    }
    private boolean isAtLeastOneCriterionValid() {
        return isTitleCriterionValid() || isAuthorNameCriterionValid() || isPublisherCriterionValid() || isCategoriesNameCriterionValid();
    }
    private boolean datesAreValid() {
        if (publishedBefore != null) {
            if (publishedAfter != null) {
                return publishedBefore > publishedAfter;
            } else {
                return publishedBefore > 0;
            }
        }
        if (publishedAfter != null) {
            return publishedAfter > 0;
        }
        return false;
    }

    public boolean isValid() {
        if (!isAtLeastOneCriterionValid() && publishedAfter == null && publishedBefore == null) {
            return false;
        }
        if (isAtLeastOneCriterionValid()) {
            return true;
        }
        return datesAreValid();
    }

    public void validate(BindingResult bindingResult) {
        if (!isAtLeastOneCriterionValid() && publishedAfter == null && publishedBefore == null) {
            bindingResult.rejectValue("title", "smartcollection.errors.atLeastOneCriterion");
            return;
        }
        if (isAtLeastOneCriterionValid()) {
            return;
        }
        if (!datesAreValid()) {
            bindingResult.rejectValue("publishedBefore", "smartcollection.errors.publishedBeforeInvalid");
            bindingResult.rejectValue("publishedAfter", "smartcollection.errors.publishedAfterInvalid");
        }
    }
}
