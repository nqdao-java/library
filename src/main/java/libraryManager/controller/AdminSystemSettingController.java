package libraryManager.controller;

import libraryManager.entity.SystemSetting;
import libraryManager.service.SystemSettingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

/**
 * Controller quản trị cấu hình tham số hệ thống ({@code /admin/settings}).
 * <p>
 * Cho phép quản trị viên xem, thêm, chỉnh sửa và xóa các cặp cấu hình nghiệp vụ.
 */
@Controller
@RequestMapping("/admin/settings")
public class AdminSystemSettingController {

    private final SystemSettingService service;

    /**
     * Khởi tạo {@link AdminSystemSettingController}.
     *
     * @param service dịch vụ quản lý cấu hình hệ thống
     */
    public AdminSystemSettingController(SystemSettingService service) {
        this.service = service;
    }

    /**
     * Hiển thị danh sách toàn bộ cấu hình hệ thống.
     *
     * @param model đối tượng truyền danh sách cấu hình ra view
     * @return tên view {@code admin/settings/list}
     */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("settings", service.listAll());
        return "admin/settings/list";
    }

    /**
     * Hiển thị form tạo mới cấu hình hệ thống.
     *
     * @param model đối tượng truyền đối tượng rỗng ra view
     * @return tên view {@code admin/settings/form}
     */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("setting", new SystemSetting());
        return "admin/settings/form";
    }

    /**
     * Lưu cấu hình hệ thống (tạo mới hoặc cập nhật).
     *
     * @param setting đối tượng {@link SystemSetting} bind từ form
     * @return chuyển hướng về {@code /admin/settings}
     */
    @PostMapping
    public String save(@ModelAttribute SystemSetting setting) {
        service.save(setting);
        return "redirect:/admin/settings";
    }

    /**
     * Hiển thị form chỉnh sửa cấu hình theo ID.
     *
     * @param id    mã định danh cấu hình
     * @param model đối tượng truyền cấu hình cần sửa ra view
     * @return tên view {@code admin/settings/form}
     */
    @GetMapping("/edit/{id}")
    public String edit(@PathVariable("id") Long id, Model model) {
        SystemSetting setting = service.findById(id).orElse(new SystemSetting());
        model.addAttribute("setting", setting);
        return "admin/settings/form";
    }

    /**
     * Xóa cấu hình theo ID.
     *
     * @param id mã định danh cấu hình cần xóa
     * @return chuyển hướng về {@code /admin/settings}
     */
    @PostMapping("/delete/{id}")
    public String delete(@PathVariable("id") Long id) {
        service.delete(id);
        return "redirect:/admin/settings";
    }
}
