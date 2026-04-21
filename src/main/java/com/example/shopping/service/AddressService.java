package com.example.shopping.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.shopping.common.BusinessException;
import com.example.shopping.entity.Address;
import com.example.shopping.mapper.AddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressMapper addressMapper;

    public Address findById(Long id) {
        return addressMapper.selectById(id);
    }

    public List<Address> findByUserId(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId).orderByDesc(Address::getIsDefault);
        return addressMapper.selectList(wrapper);
    }

    public void save(Address address) {
        if (address == null) {
            throw new BusinessException("地址信息不能为空");
        }

        // 如果设为默认地址，先取消其他默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefault(address.getUserId());
        }

        address.setCreateTime(new Date());
        addressMapper.insert(address);
    }

    public void update(Address address) {
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            clearDefault(address.getUserId());
        }
        addressMapper.updateById(address);
    }

    public void removeById(Long id) {
        addressMapper.deleteById(id);
    }

    @Transactional
    public void clearDefault(Long userId) {
        LambdaQueryWrapper<Address> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Address::getUserId, userId);
        List<Address> list = addressMapper.selectList(wrapper);
        for (Address a : list) {
            if (a.getIsDefault() == 1) {
                a.setIsDefault(0);
                addressMapper.updateById(a);
            }
        }
    }
}