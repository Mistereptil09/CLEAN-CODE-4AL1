package AL1.cleancode.domain.entities;

import AL1.cleancode.domain.valueobjects.Conformity;
import AL1.cleancode.domain.valueobjects.Evaluation;
import AL1.cleancode.domain.valueobjects.Level;
import AL1.cleancode.domain.valueobjects.Measure;
import AL1.cleancode.domain.valueobjects.Metric;
import AL1.cleancode.domain.valueobjects.Threshold;
import AL1.cleancode.domain.valueobjects.UserId;

import java.time.LocalDate;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Review card tracking a code module, its quality metric, target threshold,
 * current spaced-review level, custom tags, and last review date.
 * Domain conditions (behaviors to be implemented later):
 * - Newly created cards always start at Level.LEVEL_1 with a null lastReviewDate.
 * - Evaluating a Measure against this card returns an Evaluation.
 * - Reviewing a card updates its level (advance on CONFORM or waiver, move down 1 on
 *   MINOR_DEVIATION, reset to LEVEL_1 on MAJOR_DEVIATION) and sets lastReviewDate.
 * - A LEVEL_6 card evaluated as CONFORM becomes Level.STABILIZED and exits the review system.
 */
public class Card {

    private final UUID id;
    private final UserId ownerId;
    private final String module;
    private final Metric metric;
    private final Threshold threshold;
    private Level level;
    private final Set<String> tags;
    private LocalDate lastReviewDate;

    public Card(
            UUID id,
            UserId ownerId,
            String module,
            Metric metric,
            Threshold threshold,
            Level level,
            Set<String> tags,
            LocalDate lastReviewDate
    ) {
        if (id == null) {
            throw new IllegalArgumentException("Card id must not be null.");
        }
        if (ownerId == null) {
            throw new IllegalArgumentException("Card ownerId must not be null.");
        }
        if (module == null || module.isBlank()) {
            throw new IllegalArgumentException("Card module must not be null or blank.");
        }
        if (metric == null) {
            throw new IllegalArgumentException("Card metric must not be null.");
        }
        if (threshold == null) {
            throw new IllegalArgumentException("Card threshold must not be null.");
        }
        if (level == null) {
            throw new IllegalArgumentException("Card level must not be null.");
        }
        if (tags == null) {
            throw new IllegalArgumentException("Card tags must not be null (use an empty set if none).");
        }
        Set<String> validatedTags = new LinkedHashSet<>();
        for (String tag : tags) {
            if (tag == null || tag.isBlank()) {
                throw new IllegalArgumentException("Card tags must not contain null or blank values.");
            }
            validatedTags.add(tag);
        }

        this.id = id;
        this.ownerId = ownerId;
        this.module = module;
        this.metric = metric;
        this.threshold = threshold;
        this.level = level;
        this.tags = Collections.unmodifiableSet(validatedTags);
        this.lastReviewDate = lastReviewDate;
    }

    /**
     * Factory for newly created review cards (always starting at LEVEL_1 with no prior review date).
     */
    public static Card create(
            UUID id,
            UserId ownerId,
            String module,
            Metric metric,
            Threshold threshold,
            Set<String> tags
    ) {
        return new Card(id, ownerId, module, metric, threshold, Level.LEVEL_1, tags, null);
    }

    /**
     * Evaluates a measure against this card's threshold without mutating state.
     */
    public Evaluation evaluate(Measure measure) {
        return Evaluation.of(measure, threshold, metric.comparison());
    }

    /**
     * Records a review for this card, updating its level and lastReviewDate.
     * When {@code forceConformity} is true (waiver), the card advances as CONFORM
     * while still returning the objective Evaluation.
     */
    public Evaluation review(Measure measure, boolean forceConformity, LocalDate reviewDate) {
        if (measure == null) {
            throw new IllegalArgumentException("Review measure must not be null.");
        }
        if (reviewDate == null) {
            throw new IllegalArgumentException("Review date must not be null.");
        }
        if (level.isStabilized()) {
            throw new IllegalStateException("Stabilized cards cannot be reviewed.");
        }

        Evaluation evaluation = evaluate(measure);
        Conformity effectiveConformity = forceConformity ? Conformity.CONFORM : evaluation.conformity();
        this.level = this.level.nextLevelFor(effectiveConformity);
        this.lastReviewDate = reviewDate;
        return evaluation;
    }

    public boolean isStabilized() {
        return level.isStabilized();
    }

    public boolean hasAnyTag(Collection<String> queriedTags) {
        if (queriedTags == null || queriedTags.isEmpty()) {
            return false;
        }
        for (String queriedTag : queriedTags) {
            if (queriedTag != null && tags.contains(queriedTag)) {
                return true;
            }
        }
        return false;
    }

    public UUID getId() {
        return id;
    }

    public UserId getOwnerId() {
        return ownerId;
    }

    public String getModule() {
        return module;
    }

    public Metric getMetric() {
        return metric;
    }

    public Threshold getThreshold() {
        return threshold;
    }

    public Level getLevel() {
        return level;
    }

    public Set<String> getTags() {
        return tags;
    }

    public LocalDate getLastReviewDate() {
        return lastReviewDate;
    }

    // check equality by id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Card other)) return false;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
