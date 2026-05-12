package com.javarakesh.order_book.service;

import com.javarakesh.order_book.entity.Trader;
import com.javarakesh.order_book.exception.ResourceNotFoundException;
import com.javarakesh.order_book.repository.TraderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class TraderService {

    @Autowired
    private TraderRepository traderRepository;

    public Trader getTraderById(Long id){
        return traderRepository.findById(id).orElseThrow(()-> new ResourceNotFoundException("Trader not found with id: "+id));
    }
}
