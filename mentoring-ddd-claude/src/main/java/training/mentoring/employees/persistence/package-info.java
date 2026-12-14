/**
 * Persistence adapter of the employees module: implements the domain repository (secondary port)
 * with Spring Data JPA, using its own JPA entities.
 * <p>
 * Intentionally not part of any jMolecules layer: in the layered model the infrastructure layer is
 * the lowest one and must not depend on the domain, while this adapter does (dependency inversion).
 * Its place in the architecture is expressed and verified by the hexagonal annotations.
 */
@SecondaryAdapter
package training.mentoring.employees.persistence;

import org.jmolecules.architecture.hexagonal.SecondaryAdapter;
