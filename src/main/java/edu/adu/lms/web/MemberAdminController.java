/*
 * Name(s) Surname(s) : Ibrahim Temur, Omer Faruk Kuş
 * Student No(s)#: 231805033, 231805026
 * General Comments: Librarian MVC controller for member directory, registration, profile updates, and suspension (LMS-006).
 */
package edu.adu.lms.web;

import edu.adu.lms.admin.DuplicateEmailException;
import edu.adu.lms.admin.DuplicateMemberIdException;
import edu.adu.lms.admin.IllegalMemberStatusException;
import edu.adu.lms.admin.InvalidMemberIdException;
import edu.adu.lms.admin.InvalidMemberTypeChangeException;
import edu.adu.lms.admin.MemberAdminService;
import edu.adu.lms.admin.MemberForm;
import edu.adu.lms.admin.NonSyntheticEmailException;
import edu.adu.lms.circulation.MemberAccountService;
import edu.adu.lms.circulation.MemberAccountView;
import edu.adu.lms.domain.Member;
import edu.adu.lms.domain.enums.MemberStatus;
import edu.adu.lms.domain.enums.MemberType;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

import java.util.Locale;

@Controller
@RequestMapping("/admin/members")
public class MemberAdminController {

    private static final int DEFAULT_PAGE_SIZE = 20;

    private final MemberAdminService memberAdminService;
    private final MemberAccountService memberAccountService;

    public MemberAdminController(
            MemberAdminService memberAdminService,
            MemberAccountService memberAccountService
    ) {
        this.memberAdminService = memberAdminService;
        this.memberAccountService = memberAccountService;
    }

    @GetMapping
    public String listMembers(
            @RequestParam(name = "q", required = false) String query,
            @RequestParam(name = "type", required = false) String rawType,
            @RequestParam(name = "status", required = false) String rawStatus,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            Model model
    ) {
        MemberType type = parseMemberType(rawType);
        MemberStatus status = parseMemberStatus(rawStatus);
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 5), 50);
        Sort sort = Sort.by(Sort.Direction.ASC, "memberId");
        Page<Member> membersPage = memberAdminService.search(query, type, status, PageRequest.of(safePage, safeSize, sort));
        if (membersPage.getTotalPages() > 0 && safePage >= membersPage.getTotalPages()) {
            safePage = membersPage.getTotalPages() - 1;
            membersPage = memberAdminService.search(query, type, status, PageRequest.of(safePage, safeSize, sort));
        }

        model.addAttribute("membersPage", membersPage);
        model.addAttribute("stats", memberAdminService.getStats());
        model.addAttribute("q", query == null ? "" : query.trim());
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("memberTypes", MemberType.values());
        model.addAttribute("memberStatuses", MemberStatus.values());
        model.addAttribute("activeNav", "members");
        return "admin/member-list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        MemberForm form = new MemberForm();
        form.setMemberType(MemberType.STUDENT);
        populateFormModel(model, "create", null, form);
        return "admin/member-form";
    }

    @PostMapping
    public String createMember(
            @Valid @ModelAttribute("memberForm") MemberForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateFormModel(model, "create", null, form);
            return "admin/member-form";
        }
        try {
            Member created = memberAdminService.register(form);
            String initialPassword = memberAdminService.initialDemoPasswordFor(created.getMemberType());
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Member " + created.getMemberId() + " registered as ACTIVE (quota: "
                            + MemberAdminService.quotaFor(created.getMemberType())
                            + "). Assigned synthetic demo password: " + initialPassword
            );
            return "redirect:/admin/members";
        } catch (DuplicateMemberIdException | InvalidMemberIdException ex) {
            bindingResult.rejectValue("memberId", "memberId.invalid", ex.getMessage());
        } catch (DuplicateEmailException | NonSyntheticEmailException ex) {
            bindingResult.rejectValue("email", "email.invalid", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("memberForm.invalid", ex.getMessage());
        }
        populateFormModel(model, "create", null, form);
        return "admin/member-form";
    }

    @GetMapping("/{id}")
    public String inspectMember(@PathVariable("id") Long id, Model model) {
        MemberAccountView account = memberAccountService.loadById(id);
        model.addAttribute("account", account);
        model.addAttribute("activeNav", "members");
        return "admin/member-detail";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") Long id, Model model) {
        Member member = memberAdminService.getMemberOrThrow(id);
        populateFormModel(model, "edit", member, MemberForm.fromMember(member));
        return "admin/member-form";
    }

    @PostMapping("/{id}")
    public String updateMember(
            @PathVariable("id") Long id,
            @Valid @ModelAttribute("memberForm") MemberForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        Member existing = memberAdminService.getMemberOrThrow(id);
        form.setMemberId(existing.getMemberId());
        if (bindingResult.hasErrors()) {
            if (form.getMemberType() == null) {
                form.setMemberType(existing.getMemberType());
            }
            populateFormModel(model, "edit", existing, form);
            return "admin/member-form";
        }
        try {
            Member updated = memberAdminService.update(id, form);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Member profile updated for " + updated.getMemberId() + "."
            );
            return "redirect:/admin/members";
        } catch (InvalidMemberTypeChangeException ex) {
            form.setMemberType(existing.getMemberType());
            bindingResult.rejectValue("memberType", "memberType.immutable", ex.getMessage());
        } catch (DuplicateEmailException | NonSyntheticEmailException ex) {
            bindingResult.rejectValue("email", "email.invalid", ex.getMessage());
        } catch (IllegalArgumentException ex) {
            bindingResult.reject("memberForm.invalid", ex.getMessage());
        }
        populateFormModel(model, "edit", existing, form);
        return "admin/member-form";
    }

    @PostMapping("/{id}/suspend")
    public String suspendMember(
            @PathVariable("id") Long id,
            @RequestParam(name = "returnTo", required = false) String returnTo,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Member suspended = memberAdminService.suspend(id);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Member " + suspended.getMemberId() + " has been SUSPENDED (BR-011 circulation block active)."
            );
        } catch (IllegalMemberStatusException ex) {
            redirectAttributes.addFlashAttribute("flashError", ex.getMessage());
        }
        return "redirect:" + safeReturnTo(returnTo);
    }

    @PostMapping("/{id}/reactivate")
    public String reactivateMember(
            @PathVariable("id") Long id,
            @RequestParam(name = "returnTo", required = false) String returnTo,
            RedirectAttributes redirectAttributes
    ) {
        try {
            Member reactivated = memberAdminService.reactivate(id);
            redirectAttributes.addFlashAttribute(
                    "flashSuccess",
                    "Member " + reactivated.getMemberId() + " has been reactivated (status: ACTIVE)."
            );
        } catch (IllegalMemberStatusException ex) {
            redirectAttributes.addFlashAttribute("flashError", ex.getMessage());
        }
        return "redirect:" + safeReturnTo(returnTo);
    }

    private void populateFormModel(Model model, String mode, Member member, MemberForm form) {
        model.addAttribute("mode", mode);
        model.addAttribute("member", member);
        model.addAttribute("memberForm", form);
        model.addAttribute("memberTypes", MemberType.values());
        model.addAttribute("studentPassword", memberAdminService.initialDemoPasswordFor(MemberType.STUDENT));
        model.addAttribute("facultyPassword", memberAdminService.initialDemoPasswordFor(MemberType.ACADEMIC_STAFF));
        model.addAttribute("adminStaffPassword", memberAdminService.initialDemoPasswordFor(MemberType.ADMINISTRATIVE_STAFF));
        model.addAttribute("activeNav", "members");
    }

    private static MemberType parseMemberType(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return switch (raw.trim().toUpperCase(Locale.ROOT)) {
            case "STUDENT" -> MemberType.STUDENT;
            case "ACADEMIC_STAFF" -> MemberType.ACADEMIC_STAFF;
            case "ADMINISTRATIVE_STAFF" -> MemberType.ADMINISTRATIVE_STAFF;
            default -> null;
        };
    }

    private static MemberStatus parseMemberStatus(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return switch (raw.trim().toUpperCase(Locale.ROOT)) {
            case "ACTIVE" -> MemberStatus.ACTIVE;
            case "SUSPENDED" -> MemberStatus.SUSPENDED;
            default -> null;
        };
    }

    private static String safeReturnTo(String returnTo) {
        if (returnTo != null && returnTo.startsWith("/admin/members") && !returnTo.contains("//")) {
            return returnTo;
        }
        return "/admin/members";
    }
}
