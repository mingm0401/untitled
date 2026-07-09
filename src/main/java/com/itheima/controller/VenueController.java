package com.itheima.controller;

import com.itheima.common.Result;
import com.itheima.entity.Venue;
import com.itheima.service.VenueService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/venue")
public class VenueController {

    @Autowired private VenueService venueService;

    @GetMapping("/list")
    public Result<List<Venue>> list() {
        return Result.ok(venueService.list());
    }

    @GetMapping("/{id}")
    public Result<Venue> getById(@PathVariable Long id) {
        return Result.ok(venueService.getById(id));
    }

    @PostMapping
    public Result<Venue> add(@RequestBody Venue venue) {
        venueService.save(venue);
        return Result.ok("创建成功", venue);
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id, @RequestBody Venue venue) {
        venue.setId(id);
        venueService.updateById(venue);
        return Result.ok("更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id) {
        venueService.removeById(id);
        return Result.ok("删除成功");
    }
}
