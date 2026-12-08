/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Librarian-only Spring MVC controller for Book CRUD and physical copy management (LMS-005).
 */
package edu.adu.lms.web;

import edu.adu.lms.admin.BookAdminService;
import edu.adu.lms.admin.BookDeletionNotAllowedException;
import edu.adu.lms.admin.BookForm;
import edu.adu.lms.admin.CopyLifecycleService;
import edu.adu.lms.admin.DuplicateBarcodeException;
import edu.adu.lms.admin.DuplicateIsbnException;
import edu.adu.lms.admin.InvalidBarcodeException;
import edu.adu.lms.admin.InvalidIsbnException;
import edu.adu.lms.catalog.BookDetail;
import edu.adu.lms.catalog.CatalogService;
import edu.adu.lms.domain.Book;
import edu.adu.lms.domain.enums.BookCopyStatus;
import edu.adu.lms.domain.state.IllegalCopyTransitionException;
import edu.adu.lms.security.LmsUserPrincipal;
import jakarta.validation.Valid;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@Controller
@RequestMapping("/admin/books")
public class BookAdminController {

    private static final List<String> DEFAULT_CATEGORIES = List.of(
            "Art & Architecture",
            "Biography",
            "Business & Economics",
            "Computer Science",
            "Engineering",
            "History",
            "Literature",
            "Mathematics",
            "Philosophy & Psychology",
            "Reference & Encyclopedias",
            "Science"
    );

    private final BookAdminService bookAdminService;
    private final CopyLifecycleService copyLifecycleService;
    private final CatalogService catalogService;

    public BookAdminController(
            BookAdminService bookAdminService,
            CopyLifecycleService copyLifecycleService,
            CatalogService catalogService
    ) {
        this.bookAdminService = bookAdminService;
        this.copyLifecycleService = copyLifecycleService;
        this.catalogService = catalogService;
    }

    @GetMapping("/new")
    public String showCreateForm(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            Model model
    ) {
        populateFormModel(model, principal, "create", null, new BookForm());
        return "admin/book-form";
    }

    @PostMapping
    public String createBook(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @Valid @ModelAttribute("bookForm") BookForm bookForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        validateAuthorAndSubjectFields(bookForm, bindingResult);
        if (bindingResult.hasErrors()) {
            populateFormModel(model, principal, "create", null, bookForm);
            return "admin/book-form";
        }

        try {
            Book created = bookAdminService.create(bookForm);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Book '" + created.getTitle() + "' (" + created.getIsbn13() + ") created. Register physical copies below."
            );
            return "redirect:/admin/books/" + created.getIsbn13() + "/copies";
        } catch (InvalidIsbnException | DuplicateIsbnException ex) {
            bindingResult.rejectValue("isbn13", "isbn13.invalid", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("bookForm.error", ex.getMessage());
        }

        populateFormModel(model, principal, "create", null, bookForm);
        return "admin/book-form";
    }

    @GetMapping("/{isbn13}/edit")
    public String showEditForm(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @PathVariable String isbn13,
            Model model
    ) {
        Book book = bookAdminService.getBookOrThrow(isbn13);
        populateFormModel(model, principal, "edit", book.getIsbn13(), BookForm.fromBook(book));
        return "admin/book-form";
    }

    @PostMapping("/{isbn13}")
    public String updateBook(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @PathVariable String isbn13,
            @Valid @ModelAttribute("bookForm") BookForm bookForm,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        bookForm.setIsbn13(isbn13);
        validateAuthorAndSubjectFields(bookForm, bindingResult);
        if (bindingResult.hasErrors()) {
            populateFormModel(model, principal, "edit", isbn13, bookForm);
            return "admin/book-form";
        }

        try {
            Book updated = bookAdminService.update(isbn13, bookForm);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Book '" + updated.getTitle() + "' (" + updated.getIsbn13() + ") updated."
            );
            return "redirect:/catalog/" + updated.getIsbn13();
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("bookForm.error", ex.getMessage());
        }

        populateFormModel(model, principal, "edit", isbn13, bookForm);
        return "admin/book-form";
    }

    @PostMapping("/{isbn13}/delete")
    public String deleteBook(
            @PathVariable String isbn13,
            RedirectAttributes redirectAttributes
    ) {
        try {
            bookAdminService.delete(isbn13);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Book " + isbn13 + " was removed from the catalog."
            );
            return "redirect:/catalog";
        } catch (BookDeletionNotAllowedException ex) {
            redirectAttributes.addFlashAttribute("flashError", ex.getMessage());
            return "redirect:/catalog/" + isbn13;
        }
    }

    @GetMapping("/{isbn13}/copies")
    public String showCopyManagement(
            @AuthenticationPrincipal LmsUserPrincipal principal,
            @PathVariable String isbn13,
            Model model
    ) {
        BookDetail detail = catalogService.getDetail(isbn13);
        Map<String, Set<BookCopyStatus>> manualTargetsByBarcode = new LinkedHashMap<>();
        Set<String> lostLoanLockedBarcodes = new HashSet<>();
        for (BookDetail.CopyItem copy : detail.copies()) {
            boolean lostLoanLocked = copy.status() == BookCopyStatus.LOST
                    && copyLifecycleService.hasClosedLostLoan(copy.barcode());
            if (lostLoanLocked) {
                lostLoanLockedBarcodes.add(copy.barcode());
                manualTargetsByBarcode.put(copy.barcode(), Set.of());
            } else {
                manualTargetsByBarcode.put(copy.barcode(), copyLifecycleService.allowedManualTargets(copy.status()));
            }
        }

        model.addAttribute("principal", principal);
        model.addAttribute("activeNav", "books");
        model.addAttribute("book", detail);
        model.addAttribute("allStatuses", BookCopyStatus.values());
        model.addAttribute("initialStatuses", CopyLifecycleService.MANUAL_INITIAL_STATUSES);
        model.addAttribute("manualTargetsByBarcode", manualTargetsByBarcode);
        model.addAttribute("lostLoanLockedBarcodes", lostLoanLockedBarcodes);
        return "admin/copy-management";
    }

    @PostMapping("/{isbn13}/copies")
    public String registerCopy(
            @PathVariable String isbn13,
            @RequestParam String barcode,
            @RequestParam(required = false) BookCopyStatus initialStatus,
            RedirectAttributes redirectAttributes
    ) {
        try {
            var copy = copyLifecycleService.registerCopy(isbn13, barcode, initialStatus);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Copy " + copy.getBarcode() + " registered with status " + copy.getStatus() + "."
            );
        } catch (InvalidBarcodeException | DuplicateBarcodeException | IllegalCopyTransitionException ex) {
            redirectAttributes.addFlashAttribute("flashError", ex.getMessage());
        }
        return "redirect:/admin/books/" + isbn13 + "/copies";
    }

    @PostMapping("/{isbn13}/copies/{barcode}/status")
    public String changeCopyStatus(
            @PathVariable String isbn13,
            @PathVariable String barcode,
            @RequestParam(required = false) BookCopyStatus targetStatus,
            RedirectAttributes redirectAttributes
    ) {
        try {
            var updated = copyLifecycleService.changeStatusManually(isbn13, barcode, targetStatus);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Copy " + updated.getBarcode() + " transitioned to " + updated.getStatus() + "."
            );
        } catch (IllegalCopyTransitionException ex) {
            redirectAttributes.addFlashAttribute("flashError", ex.getMessage());
        }
        return "redirect:/admin/books/" + isbn13 + "/copies";
    }

    private void populateFormModel(
            Model model,
            LmsUserPrincipal principal,
            String mode,
            String bookIsbn,
            BookForm bookForm
    ) {
        model.addAttribute("principal", principal);
        model.addAttribute("activeNav", "books");
        model.addAttribute("mode", mode);
        model.addAttribute("bookIsbn", bookIsbn);
        model.addAttribute("bookForm", bookForm);
        model.addAttribute("categories", mergedCategories(bookForm.getCategory()));
    }

    private List<String> mergedCategories(String currentCategory) {
        Set<String> merged = new TreeSet<>(DEFAULT_CATEGORIES);
        merged.addAll(catalogService.listCategories());
        if (currentCategory != null && !currentCategory.isBlank()) {
            merged.add(currentCategory.trim());
        }
        return List.copyOf(merged);
    }

    private static void validateAuthorAndSubjectFields(BookForm form, BindingResult bindingResult) {
        List<String> authors = form.parseAuthors();
        if (authors.isEmpty() || authors.size() > 5) {
            if (!bindingResult.hasFieldErrors("authorsText")) {
                bindingResult.rejectValue("authorsText", "authors.bounds",
                        "Provide between 1 and 5 comma-separated authors.");
            }
        } else if (form.hasOversizedAuthor() && !bindingResult.hasFieldErrors("authorsText")) {
            bindingResult.rejectValue("authorsText", "authors.length",
                    "Each author name must not exceed " + BookForm.MAX_AUTHOR_LENGTH + " characters.");
        }
        if (form.hasOversizedSubject() && !bindingResult.hasFieldErrors("subjectsText")) {
            bindingResult.rejectValue("subjectsText", "subjects.length",
                    "Each subject must not exceed " + BookForm.MAX_SUBJECT_LENGTH + " characters.");
        }
    }
}
