package com.pratik.ems.controller;

import com.pratik.ems.dto.EmployeeForm;
import com.pratik.ems.dto.ValidationGroups;
import com.pratik.ems.entity.Employee;
import com.pratik.ems.exception.FormFieldException;
import com.pratik.ems.service.DepartmentService;
import com.pratik.ems.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private static final int PAGE_SIZE = 8;

    private final EmployeeService employeeService;
    private final DepartmentService departmentService;

    public EmployeeController(EmployeeService employeeService, DepartmentService departmentService) {
        this.employeeService = employeeService;
        this.departmentService = departmentService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Long departmentId,
                       @RequestParam(defaultValue = "0") int page,
                       Model model) {
        Page<Employee> employees = employeeService.search(keyword, departmentId, page, PAGE_SIZE);
        model.addAttribute("employees", employees);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("departmentId", departmentId);
        model.addAttribute("departments", departmentService.findAll());
        return "employees/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        model.addAttribute("employee", employeeService.getById(id));
        return "employees/detail";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("employeeForm", new EmployeeForm());
        addCreateContext(model);
        return "employees/form";
    }

    @PostMapping
    public String create(@Validated(ValidationGroups.Create.class) @ModelAttribute("employeeForm") EmployeeForm form,
                         BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addCreateContext(model);
            return "employees/form";
        }
        try {
            Employee saved = employeeService.create(form);
            redirectAttributes.addFlashAttribute("successMessage",
                    saved.getFullName() + " was added with employee ID " + saved.getEmpCode());
            return "redirect:/employees/" + saved.getId();
        } catch (FormFieldException ex) {
            result.rejectValue(ex.getField(), "invalid", ex.getMessage());
            addCreateContext(model);
            return "employees/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("employeeForm", employeeService.getForm(id));
        addEditContext(model, id);
        return "employees/form";
    }

    @PostMapping("/{id}/edit")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("employeeForm") EmployeeForm form,
                         BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            addEditContext(model, id);
            return "employees/form";
        }
        try {
            Employee saved = employeeService.update(id, form);
            redirectAttributes.addFlashAttribute("successMessage", "Details of " + saved.getFullName() + " were updated");
            return "redirect:/employees/" + id;
        } catch (FormFieldException ex) {
            result.rejectValue(ex.getField(), "invalid", ex.getMessage());
            addEditContext(model, id);
            return "employees/form";
        }
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        Employee employee = employeeService.getById(id);
        employeeService.delete(id);
        redirectAttributes.addFlashAttribute("successMessage", employee.getFullName() + " was removed");
        return "redirect:/employees";
    }

    private void addCreateContext(Model model) {
        model.addAttribute("editMode", false);
        addFormOptions(model);
    }

    private void addEditContext(Model model, Long id) {
        model.addAttribute("editMode", true);
        model.addAttribute("employee", employeeService.getById(id));
        addFormOptions(model);
    }

    private void addFormOptions(Model model) {
        model.addAttribute("departments", departmentService.findAll());
        model.addAttribute("educationLevels", EmployeeForm.EDUCATION_LEVELS);
    }
}
