/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Spring MVC controller for authenticated catalog search and book detail pages (LMS-004).
 */
package edu.adu.lms.web;

import edu.adu.lms.catalog.AvailabilityFilter;
import edu.adu.lms.catalog.BookDetail;
import edu.adu.lms.catalog.BookSummary;
import edu.adu.lms.catalog.CatalogSearchCriteria;
import edu.adu.lms.catalog.CatalogService;
import edu.adu.lms.circulation.ReservationService;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.security.LmsUserPrincipal;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/catalog")
public class CatalogController {

    private static final List<Integer> PAGE_SIZES = List.of(10, 25, 50);

    private final CatalogService catalogService;
    private final ReservationService reservationService;

    public CatalogController(CatalogService catalogService, ReservationService reservationService) {
        this.catalogService = catalogService;
        this.reservationService = reservationService;
    }

    @GetMapping
    public String listCatalog(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String availability,
            @RequestParam(required = false) Integer page,
            @RequestParam(required = false) Integer size,
            Model model
    ) {
        CatalogSearchCriteria criteria = CatalogSearchCriteria.of(q, category, availability, page, size);
        Page<BookSummary> results = catalogService.search(criteria);

        model.addAttribute("principal", principal);
        model.addAttribute("activeNav", "catalog");
        model.addAttribute("criteria", criteria);
        model.addAttribute("results", results);
        model.addAttribute("categories", catalogService.listCategories());
        model.addAttribute("stats", catalogService.getCatalogStats());
        model.addAttribute("availabilityOptions", AvailabilityFilter.values());
        model.addAttribute("hasActiveFilters", criteria.hasActiveFilters());
        model.addAttribute("pageSizes", PAGE_SIZES);
        return "catalog/list";
    }

    @GetMapping("/{isbn13}")
    public String showBookDetail(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @PathVariable String isbn13,
            Model model
    ) {
        BookDetail detail = catalogService.getDetail(isbn13);

        model.addAttribute("principal", principal);
        model.addAttribute("activeNav", "catalog");
        model.addAttribute("book", detail);
        model.addAttribute("allStatuses", BookCopyStatus.values());
        model.addAttribute("openReservationCount", reservationService.countOpenForBook(detail.isbn13()));
        model.addAttribute("memberHasOpenReservation",
                principal != null && !principal.isLibrarian()
                        && reservationService.memberHasOpenReservation(principal.getPrincipalKey(), detail.isbn13()));
        return "catalog/detail";
    }
}
