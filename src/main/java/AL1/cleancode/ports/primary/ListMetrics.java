package AL1.cleancode.ports.primary;

import AL1.cleancode.domain.valueobjects.Metric;

import java.util.List;

/**
 * Primary port (use case) returning all available quality metrics.
 */
public interface ListMetrics {

    List<Metric> execute();
}
