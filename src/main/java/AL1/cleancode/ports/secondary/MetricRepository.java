package AL1.cleancode.ports.secondary;

import AL1.cleancode.domain.valueobjects.Metric;

import java.util.List;
import java.util.Optional;

/**
 * Secondary port providing the catalog of available quality metric definitions.
 */
public interface MetricRepository {

    List<Metric> findAll();

    Optional<Metric> findByCode(String code);
}
