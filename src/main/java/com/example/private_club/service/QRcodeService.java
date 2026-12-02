package com.example.private_club.service;

import com.example.private_club.entity.QRcode;
import com.example.private_club.repository.QRcodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class QRcodeService {

    private final QRcodeRepository qRcodeRepository;
}
