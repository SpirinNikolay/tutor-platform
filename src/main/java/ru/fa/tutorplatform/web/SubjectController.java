package ru.fa.tutorplatform.web;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.fa.tutorplatform.domain.Subject;
import ru.fa.tutorplatform.repo.SubjectRepository;

@Controller
@RequestMapping("/subjects")
public class SubjectController {

    private final SubjectRepository subjectRepository;

    public SubjectController(SubjectRepository subjectRepository) {
        this.subjectRepository = subjectRepository;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String q,
                       @RequestParam(required = false, defaultValue = "name") String sort,
                       @RequestParam(required = false, defaultValue = "asc") String dir,
                       Model model) {

        var list = (q == null || q.isBlank())
                ? subjectRepository.findAll()
                : subjectRepository.findByNameContainingIgnoreCase(q.trim());

        if ("name".equalsIgnoreCase(sort)) {
            list.sort((a, b) -> {
                String an = a.getName() == null ? "" : a.getName();
                String bn = b.getName() == null ? "" : b.getName();
                return an.compareToIgnoreCase(bn);
            });
        }
        if ("desc".equalsIgnoreCase(dir)) {
            java.util.Collections.reverse(list);
        }

        model.addAttribute("subjects", list);
        model.addAttribute("q", q == null ? "" : q);
        model.addAttribute("sort", sort);
        model.addAttribute("dir", dir);

        return "subjects/list";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("subject", new Subject());
        return "subjects/form";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public String create(@RequestParam String name, RedirectAttributes ra) {
        String n = name == null ? "" : name.trim();
        if (n.isBlank()) {
            ra.addFlashAttribute("error", "Название предмета не может быть пустым");
            return "redirect:/subjects/new";
        }
        Subject s = new Subject();
        s.setName(n);
        subjectRepository.save(s);
        ra.addFlashAttribute("msg", "Предмет добавлен");
        return "redirect:/subjects";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model, RedirectAttributes ra) {
        return subjectRepository.findById(id)
                .map(s -> {
                    model.addAttribute("subject", s);
                    return "subjects/form";
                })
                .orElseGet(() -> {
                    ra.addFlashAttribute("error", "Предмет не найден");
                    return "redirect:/subjects";
                });
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @RequestParam String name, RedirectAttributes ra) {
        String n = name == null ? "" : name.trim();
        if (n.isBlank()) {
            ra.addFlashAttribute("error", "Название предмета не может быть пустым");
            return "redirect:/subjects/" + id + "/edit";
        }

        Subject s = subjectRepository.findById(id).orElse(null);
        if (s == null) {
            ra.addFlashAttribute("error", "Предмет не найден");
            return "redirect:/subjects";
        }

        s.setName(n);
        subjectRepository.save(s);
        ra.addFlashAttribute("msg", "Предмет обновлен");
        return "redirect:/subjects";
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        if (!subjectRepository.existsById(id)) {
            ra.addFlashAttribute("error", "Предмет не найден");
            return "redirect:/subjects";
        }
        subjectRepository.deleteById(id);
        ra.addFlashAttribute("msg", "Предмет удален");
        return "redirect:/subjects";
    }
}
