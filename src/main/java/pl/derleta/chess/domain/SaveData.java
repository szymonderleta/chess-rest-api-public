package pl.derleta.chess.domain;


/**
 * Represents a marker interface for classes that can store or process data.
 *
 * <p>
 * The {@code SaveData} interface is designed as a foundational contract for data-related
 * entities. It is intended to be extended by other interfaces or classes that involve
 * the handling, processing, or persistence of data. Implementing classes is expected
 * to define their own specific behaviors and data semantics while conforming to this
 * baseline structure.
 *
 * <p>
 * Typically used in data processing pipelines or storage mechanisms, this interface can
 * serve as a common type for operations that require a unified data-handling contract.
 *
 * <p>
 * Subinterfaces or classes extending this interface may provide detailed implementations
 * tailored to specific data management use cases.
 */
public interface SaveData {
}
