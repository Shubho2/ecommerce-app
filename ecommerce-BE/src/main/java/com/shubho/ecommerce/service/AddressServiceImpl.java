package com.shubho.ecommerce.service;

import com.shubho.ecommerce.exceptions.ResourceNotFoundException;
import com.shubho.ecommerce.model.Address;
import com.shubho.ecommerce.model.User;
import com.shubho.ecommerce.payload.AddressDTO;
import com.shubho.ecommerce.repositories.AddressRepository;
import com.shubho.ecommerce.repositories.UserRepository;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressServiceImpl implements AddressService {
    private final ModelMapper modelMapper;
    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressServiceImpl(AddressRepository addressRepository, UserRepository userRepository, ModelMapper modelMapper) {
        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public AddressDTO createAddress(AddressDTO addressDTO, User user) {
        Address address = modelMapper.map(addressDTO, Address.class);

        List<Address> addressList = user.getAddresses();
        addressList.add(address);
        user.setAddresses(addressList);

        address.setUser(user);
        Address savedAddress = addressRepository.save(address);

        return modelMapper.map(savedAddress, AddressDTO.class);
    }

    @Override
    public List<AddressDTO> getAddresses() {
        List<Address> addresses = addressRepository.findAll();
        return addresses.stream()
                .map(address -> modelMapper.map(address, AddressDTO.class))
                .toList();
    }

    @Override
    public AddressDTO getAddressById(Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId", addressId));
        return modelMapper.map(address, AddressDTO.class);
    }

    @Override
    public List<AddressDTO> getUserAddresses(User user) {
        List<Address> addresses = user.getAddresses();
        return addresses.stream()
                .map(address -> modelMapper.map(address, AddressDTO.class))
                .toList();
    }

    @Override
    public AddressDTO updateAddress(Long addressId, AddressDTO addressDTO) {
        Address existingAddress = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId", addressId));

        if (addressDTO.getCity() != null) {
            existingAddress.setCity(addressDTO.getCity());
        }
        if (addressDTO.getCountry() != null) {
            existingAddress.setCountry(addressDTO.getCountry());
        }
        if (addressDTO.getState() != null) {
            existingAddress.setState(addressDTO.getState());
        }
        if (addressDTO.getStreet() != null) {
            existingAddress.setStreet(addressDTO.getStreet());
        }
        if (addressDTO.getBuildingName() != null) {
            existingAddress.setBuildingName(addressDTO.getBuildingName());
        }
        if (addressDTO.getZipcode() != null) {
            existingAddress.setZipcode(addressDTO.getZipcode());
        }

        User user = existingAddress.getUser();
        removeAddressFromUser(user, addressId);
        userRepository.save(user);
        Address updatedAddress = addressRepository.save(existingAddress);
        return modelMapper.map(updatedAddress, AddressDTO.class);
    }

    @Override
    public String deleteAddress(Long addressId) {
        Address existingAddress = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "addressId", addressId));

        User user = existingAddress.getUser();
        removeAddressFromUser(user, addressId);
        userRepository.save(user);

        addressRepository.delete(existingAddress);
        return "Address with id " + addressId + " deleted successfully.";
    }

    private void removeAddressFromUser(User user, Long addressId) {
        if (user != null) {
            user.getAddresses().removeIf(address -> address.getAddressId().equals(addressId));
        }
    }
}
