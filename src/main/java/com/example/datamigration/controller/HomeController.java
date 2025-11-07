package com.example.datamigration.controller;

import com.example.datamigration.model.User;
import com.example.datamigration.model.UserCopy;
import com.example.datamigration.repository.UserCopyRepository;
import com.example.datamigration.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Controller
public class HomeController {
    private final UserService userService;
    private final UserCopyRepository userCopyRepository;

    public HomeController(UserService userService, UserCopyRepository userCopyRepository) {
        this.userService = userService;
        this.userCopyRepository = userCopyRepository;
    }

    @GetMapping({"/", "/upload"})
    public String uploadPage() { 
    	return "upload"; }

    @PostMapping("/upload-file")
    public String uploadFile(@RequestParam("file") MultipartFile file, Model model) {
        List<String> messages = new ArrayList<>();
        try (InputStream is = file.getInputStream();
             Workbook workbook = new XSSFWorkbook(is)) {
            Sheet sheet = workbook.getSheetAt(0);
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            boolean header = true;
            for (Row row : sheet) {
                if (header) { header = false; continue; }
                User u = new User();
                u.setName(getCellString(row.getCell(0)));
                String dobStr = getCellString(row.getCell(1));
                if (dobStr!=null && !dobStr.isBlank()) {
                    try {
                        u.setDob(LocalDate.parse(dobStr, fmt));
                    } catch (Exception e) { /* ignore parse error */ }
                }
                u.setEmail(getCellString(row.getCell(2)));
                u.setPassword(getCellString(row.getCell(3)));
                u.setPhone(getCellString(row.getCell(4)));
                u.setGender(getCellString(row.getCell(5)));
                u.setAddress(getCellString(row.getCell(6)));
                if (u.getEmail()==null || u.getEmail().isBlank()) {
                    messages.add("Skipped row due to empty email");
                    continue;
                }
                userService.save(u);
            }
            messages.add("Upload processed successfully");
        } catch (Exception e) {
            messages.add("Error: " + e.getMessage());
        }
        model.addAttribute("messages", messages);
        return "upload"; 
    }

    private String getCellString(Cell c) {
        if (c==null) return null;
        if (c.getCellType()==CellType.STRING) return c.getStringCellValue().trim();
        if (c.getCellType()==CellType.NUMERIC) {
            if (DateUtil.isCellDateFormatted(c)) {
                LocalDate d = c.getLocalDateTimeCellValue().toLocalDate();
                return d.toString();
            } else {
                double v = c.getNumericCellValue();
                long lv = (long) v;
                if (Math.abs(v - lv) < 0.00001) return String.valueOf(lv);
                return String.valueOf(v);
            }
        }
        return c.toString().trim();
    }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    @PostMapping("/do-login")
    public String doLogin(@RequestParam String email, @RequestParam String password, Model model) {
        boolean ok = userService.authenticate(email, password);
        model.addAttribute("success", ok);
        return "login-result";
    }

    @GetMapping("/migrate")
    public String migratePage(Model model) {
        model.addAttribute("users", userService.findAll());
        model.addAttribute("copies", userCopyRepository.findAll());
        return "migrate";
    }

    @PostMapping("/do-migrate")
    public String doMigrate(Model model) {
        int migrated = userService.migrateAllToCopy();
        model.addAttribute("migrated", migrated);
        model.addAttribute("users", userService.findAll());
        model.addAttribute("copies", userCopyRepository.findAll());
        return "migrate";
    }
}
