package com.jrprofessor.usermanagement.controller

import com.jrprofessor.usermanagement.dto.request.address.AddressResponse
import com.jrprofessor.usermanagement.dto.request.address.CreateAddressRequest
import com.jrprofessor.usermanagement.dto.request.address.UpdateAddressRequest
import com.jrprofessor.usermanagement.dto.response.ApiResponse
import com.jrprofessor.usermanagement.service.AddressService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/addresses")
class AddressController(val addressService: AddressService) {

    @DeleteMapping("/{id}")
    fun deleteAddress(
        @PathVariable id: Long
    ): ResponseEntity<ApiResponse<Unit>> {

        addressService.deleteAddress(id)

        return ResponseEntity.ok(
            ApiResponse(
                statusCode = HttpStatus.OK.value(),
                success = true,
                message = "Address deleted successfully",
                data = Unit
            )
        )
    }

    @PutMapping("/{addressId}")
    fun updateAddress(
        @PathVariable addressId: Long,
        @RequestBody request: UpdateAddressRequest
    ): ResponseEntity<ApiResponse<AddressResponse>> {
        val address = addressService.updateAddress(addressId, request)
        return ResponseEntity
            .status(HttpStatus.OK)
            .body(
                ApiResponse(
                    statusCode = HttpStatus.OK.value(),
                    success = true,
                    message = "Address Updated Successfully",
                    data = address
                )
            )
    }


}