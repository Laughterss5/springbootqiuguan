package com.ytt.sports.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ytt.sports.entity.Venue;
import com.ytt.sports.mapper.VenueMapper;
import com.ytt.sports.service.VenueService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VenueServiceImpl extends ServiceImpl<VenueMapper, Venue> implements VenueService {
    @Override
    @Cacheable(cacheNames = "venues")
    public List<Venue> listAll() {
        return list();
    }

    @Override
    @CacheEvict(cacheNames = "venues", allEntries = true)
    public boolean save(Venue entity) {
        return super.save(entity);
    }

    @Override
    @CacheEvict(cacheNames = "venues", allEntries = true)
    public boolean updateById(Venue entity) {
        return super.updateById(entity);
    }

    @Override
    @CacheEvict(cacheNames = "venues", allEntries = true)
    public boolean removeById(java.io.Serializable id) {
        return super.removeById(id);
    }
}
