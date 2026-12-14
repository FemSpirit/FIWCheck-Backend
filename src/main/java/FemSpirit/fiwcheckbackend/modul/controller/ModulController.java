package FemSpirit.fiwcheckbackend.modul.controller;

import FemSpirit.fiwcheckbackend.modul.dto.ModulDetailResponseDTO;
import FemSpirit.fiwcheckbackend.modul.dto.ModulUebersichtResponseDTO;
import FemSpirit.fiwcheckbackend.modul.service.ModulService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/module")
public class ModulController {

  private final ModulService modulService;

  public ModulController(ModulService modulService) {
    this.modulService = modulService;
  }

  @GetMapping
  public ResponseEntity<List<ModulUebersichtResponseDTO>> getAllModules(
    @RequestParam(required = false) Integer semester) {

    return ResponseEntity.ok(modulService.getAllModules(semester));
  }

  /**
   * Ruft ein spezifisches Modul anhand seiner ID ab.
   *
   * @param id Die ID des Moduls aus der URL
   * @return Das ModulDetailResponseDTO und HTTP-Status 200 (OK) oder 404, falls es nicht existiert
   */
  @GetMapping("/{id}")
  public ResponseEntity<ModulDetailResponseDTO> getModulByID(@PathVariable Long id) {
    return ResponseEntity.ok(modulService.getModulById(id));
  }

}
