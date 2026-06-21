
package adt;


public interface FirstOrDefaultClause<T> {

    /**
     * Task: Match first or default record
     *
     * @param element
     * @return
     */
    boolean match(T element);
}
