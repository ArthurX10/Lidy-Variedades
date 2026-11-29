package com.loja.LidyVariedades.service;

import com.loja.LidyVariedades.model.StoreSettings;
import com.loja.LidyVariedades.repository.StoreSettingsRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class ConfiguracaoService {

    private final StoreSettingsRepository storeSettingsRepository;

    @Autowired
    public ConfiguracaoService(StoreSettingsRepository storeSettingsRepository) {
        this.storeSettingsRepository = storeSettingsRepository;
    }

    @Transactional(readOnly = true)
    public Optional<StoreSettings> obter() {
        return storeSettingsRepository.findById(1L);
    }

    public StoreSettings salvar(StoreSettings settings) {
        return storeSettingsRepository.save(settings);
    }
}