package musimsa.ratingservice.controller;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import musimsa.ratingservice.dto.RatingRequestDto;
import musimsa.ratingservice.service.RatingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/ratings")
@RequiredArgsConstructor
public class RatingController {
    private final RatingService ratingService;

    // 1.평점 등록 또는 변경
    @PostMapping()
    public ResponseEntity<Void> saveOrUpdate(@RequestBody RatingRequestDto ratingRequestDto, @RequestHeader("X-User-Id") Long userId){
        ratingService.saveOrUpdate(ratingRequestDto,userId);
        return ResponseEntity.ok().build();
    }
}
