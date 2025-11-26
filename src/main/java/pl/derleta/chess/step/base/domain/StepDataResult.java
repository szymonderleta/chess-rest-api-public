package pl.derleta.chess.step.base.domain;

import lombok.Getter;

import java.util.List;


/**
 * A generic container that wraps either a single instance or a list of instances of type {@code T}.
 * This class is useful when a method needs to return either a single object or a collection of objects,
 * depending on the context or data available.
 *
 * @param <T> the type of the object(s) being wrapped
 */
@Getter
public class StepDataResult<T> {

    private final T single;
    private final List<T> list;

    public StepDataResult(T single) {
        this.single = single;
        this.list = null;
    }

    public StepDataResult(List<T> list) {
        this.single = null;
        this.list = list;
    }

    public boolean isList() {
        return list != null;
    }

}
