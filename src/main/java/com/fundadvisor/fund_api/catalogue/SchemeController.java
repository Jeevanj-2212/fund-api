package com.fundadvisor.fund_api.catalogue;

import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * {@code GET /api/v1/schemes?q={text}} — API contract §1.
 *
 * <p>Without this endpoint the API cannot be used at all: every other endpoint takes scheme
 * codes, and nobody knows their fund's scheme code.
 *
 * <p>Returns a bare JSON array, because that is what the frozen contract shows. A wrapper object
 * would be the more extensible choice and is what most APIs do — but the contract is frozen, and
 * adding an envelope now would break every client written against it. That is exactly the
 * discipline freezing a contract is for.
 */
@RestController
@RequestMapping("/api/v1/schemes")
@RequiredArgsConstructor
public class SchemeController {

    private final SchemeSearchService schemeSearchService;

    /**
     * <p>{@code q} is mandatory and must be at least 3 characters; both rules produce a 400 with
     * no code of mine. A missing parameter fails because {@code @RequestParam} is required by
     * default, and a short one fails because Spring applies method validation automatically when
     * a controller parameter carries a constraint annotation. Declaring the rule beats writing an
     * {@code if} that throws — the constraint is visible to anyone reading the signature, and it
     * cannot be forgotten in a second code path.
     *
     * <p>The 3-character floor exists because {@code %a%} matches most of a 14,573-row catalogue,
     * and the first 20 rows of that are meaningless to the caller.
     *
     * <p>The upper bound of 100 is not in the contract and is defensive: there is no legitimate
     * fund name longer than that, and it stops a multi-megabyte query string from reaching the
     * database.
     */
    @GetMapping
    public List<SchemeSummary> search(
            @RequestParam @Size(min = 3, max = 100) String q
    ) {
        return schemeSearchService.search(q);
    }
}
