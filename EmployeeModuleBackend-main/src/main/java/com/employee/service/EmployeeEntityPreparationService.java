package com.employee.service;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.employee.dto.AddressInfoDTO;
import com.employee.dto.AgreementInfoDTO;
import com.employee.dto.BankInfoDTO;
import com.employee.dto.BasicInfoDTO;
import com.employee.dto.CategoryInfoDTO;
import com.employee.dto.DocumentDTO;
import com.employee.dto.FamilyInfoDTO;
import com.employee.dto.PreviousEmployerInfoDTO;
import com.employee.dto.QualificationDTO;
import com.employee.entity.BankDetails;
import com.employee.entity.EmpChequeDetails;
import com.employee.entity.EmpDetails;
import com.employee.entity.EmpaddressInfo;
import com.employee.entity.EmpDocuments;
import com.employee.entity.EmpExperienceDetails;
import com.employee.entity.EmpFamilyDetails;
import com.employee.entity.EmpPaymentType;
import com.employee.entity.EmpPfDetails;
import com.employee.entity.EmpQualification;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.OrgBank;
import com.employee.entity.OrgBankBranch;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.BankDetailsRepository;
import com.employee.repository.BloodGroupRepository;
import com.employee.repository.CampusRepository;
import com.employee.repository.CasteRepository;
import com.employee.repository.CategoryRepository;
import com.employee.repository.CityRepository;
import com.employee.repository.CountryRepository;
import com.employee.repository.DepartmentRepository;
import com.employee.repository.DesignationRepository;
import com.employee.repository.EmpChequeDetailsRepository;
import com.employee.repository.EmpDocTypeRepository;
import com.employee.repository.EmpPaymentTypeRepository;
import com.employee.repository.EmpaddressInfoRepository;
import com.employee.repository.EmpDocumentsRepository;
import com.employee.repository.EmpExperienceDetailsRepository;
import com.employee.repository.EmpFamilyDetailsRepository;
import com.employee.repository.EmpQualificationRepository;
import com.employee.repository.EmployeeCheckListStatusRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.EmployeeTypeRepository;
import com.employee.repository.GenderRepository;
import com.employee.repository.JoiningAsRepository;
import com.employee.repository.MaritalStatusRepository;
import com.employee.repository.ModeOfHiringRepository;
import com.employee.repository.OrgBankBranchRepository;
import com.employee.repository.OrgBankRepository;
import com.employee.repository.QualificationDegreeRepository;
import com.employee.repository.QualificationRepository;
import com.employee.repository.RelationRepository;
import com.employee.repository.RelegionRepository;
import com.employee.repository.StateRepository;
import com.employee.repository.WorkingModeRepository;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Collectors;

/**
 * Service for Employee Entity Preparation operations.
 * Contains entity creation/preparation methods extracted from EmployeeService for better organization.
 * 
 * This service handles:
 * - PF Details entity preparation
 * - Experience entity creation
 * - Qualification entity creation
 * - Document entity creation
 * - Family Group Photo document creation
 * - Address entity creation
 * - Family Member entity creation
 */
@Service
public class EmployeeEntityPreparationService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeEntityPreparationService.class);

    @Autowired
    private CountryRepository countryRepository;
    @Autowired
    private StateRepository stateRepository;
    @Autowired
    private CityRepository cityRepository;
    @Autowired
    private RelationRepository relationRepository;
    @Autowired
    private GenderRepository genderRepository;
    @Autowired
    private BloodGroupRepository bloodGroupRepository;
    @Autowired
    private EmpDocTypeRepository empDocTypeRepository;
    @Autowired
    private QualificationRepository qualificationRepository;
    @Autowired
    private QualificationDegreeRepository qualificationDegreeRepository;
    @Autowired
    private EmployeeRepository employeeRepository;
    @Autowired
    private EmpaddressInfoRepository empaddressInfoRepository;
    @Autowired
    private EmpFamilyDetailsRepository empFamilyDetailsRepository;
    @Autowired
    private EmpExperienceDetailsRepository empExperienceDetailsRepository;
    @Autowired
    private EmpQualificationRepository empQualificationRepository;
    @Autowired
    private EmpDocumentsRepository empDocumentsRepository;
    @Autowired
    private BankDetailsRepository bankDetailsRepository;
    @Autowired
    private CampusRepository campusRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private DesignationRepository designationRepository;
    @Autowired
    private EmployeeTypeRepository employeeTypeRepository;
    @Autowired
    private EmployeeCheckListStatusRepository employeeCheckListStatusRepository;
    @Autowired
    private CasteRepository casteRepository;
    @Autowired
    private RelegionRepository relegionRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private MaritalStatusRepository maritalStatusRepository;
    @Autowired
    private WorkingModeRepository workingModeRepository;
    @Autowired
    private JoiningAsRepository joiningAsRepository;
    @Autowired
    private ModeOfHiringRepository modeOfHiringRepository;
    @Autowired
    private EmpPaymentTypeRepository empPaymentTypeRepository;
    @Autowired
    private OrgBankRepository orgBankRepository;
    @Autowired
    private OrgBankBranchRepository orgBankBranchRepository;
    @Autowired
    private EmpChequeDetailsRepository empChequeDetailsRepository;

    /**
     * Prepare EmpPfDetails entity WITHOUT saving
     * Only stores previous UAN number and previous ESI number (not current PF/ESI/UAN)
     */
    public EmpPfDetails prepareEmpPfDetailsEntity(BasicInfoDTO basicInfo, Employee employee) {
        if (basicInfo == null) return null;

        // Only check for previous UAN and previous ESI numbers
        if (basicInfo.getPreUanNum() == null && basicInfo.getPreEsiNum() == null) {
            return null;
        }

        EmpPfDetails empPfDetails = new EmpPfDetails();
        empPfDetails.setEmployee_id(employee);

        // Only store previous UAN and previous ESI numbers
        empPfDetails.setPre_uan_no(basicInfo.getPreUanNum());
        empPfDetails.setPre_esi_no(basicInfo.getPreEsiNum());

        // Do NOT store current PF/ESI/UAN numbers at HR level
        // empPfDetails.setPf_no(basicInfo.getPfNo());
        // empPfDetails.setPf_join_date(basicInfo.getPfJoinDate());
        // empPfDetails.setUan_no(basicInfo.getUanNo());
        // empPfDetails.setEsi_no(basicInfo.getEsiNo());

        empPfDetails.setIs_active(1);

        return empPfDetails;
    }

    /**
     * Helper method to create Experience entity
     */
    public EmpExperienceDetails createExperienceEntity(PreviousEmployerInfoDTO.EmployerDetailsDTO employerDTO, Employee employee) {
        EmpExperienceDetails experience = new EmpExperienceDetails();
        experience.setEmployee_id(employee);

        if (employerDTO.getCompanyName() != null) {
            String companyName = employerDTO.getCompanyName().trim();
            if (companyName.length() > 50) {
                companyName = companyName.substring(0, 50);
            }
            experience.setPre_organigation_name(companyName);
        } else {
            throw new ResourceNotFoundException("Company Name is required (NOT NULL column)");
        }

        if (employerDTO.getFromDate() != null) {
            experience.setDate_of_join(employerDTO.getFromDate());
        } else {
            throw new ResourceNotFoundException("From Date is required (NOT NULL column)");
        }

        if (employerDTO.getToDate() != null) {
            experience.setDate_of_leave(employerDTO.getToDate());
        } else {
            throw new ResourceNotFoundException("To Date is required (NOT NULL column)");
        }

        if (employerDTO.getDesignation() != null) {
            String designation = employerDTO.getDesignation().trim();
            if (designation.length() > 50) {
                designation = designation.substring(0, 50);
            }
            experience.setDesignation(designation);
        } else {
            throw new ResourceNotFoundException("Designation is required (NOT NULL column)");
        }

        if (employerDTO.getLeavingReason() != null) {
            String leavingReason = employerDTO.getLeavingReason().trim();
            if (leavingReason.length() > 50) {
                leavingReason = leavingReason.substring(0, 50);
            }
            experience.setLeaving_reason(leavingReason);
        } else {
            throw new ResourceNotFoundException("Leaving Reason is required (NOT NULL column)");
        }

        if (employerDTO.getNatureOfDuties() != null) {
            String natureOfDuties = employerDTO.getNatureOfDuties().trim();
            if (natureOfDuties.length() > 50) {
                natureOfDuties = natureOfDuties.substring(0, 50);
            }
            experience.setNature_of_duties(natureOfDuties);
        } else {
            throw new ResourceNotFoundException("Nature of Duties is required (NOT NULL column)");
        }

        String companyAddress = employerDTO.getCompanyAddressLine1() != null ? employerDTO.getCompanyAddressLine1() : "";
        if (employerDTO.getCompanyAddressLine2() != null) {
            companyAddress += " " + employerDTO.getCompanyAddressLine2();
        }
        if (companyAddress.trim().isEmpty()) {
            throw new ResourceNotFoundException("Company Address is required (NOT NULL column)");
        }
        String trimmedAddress = companyAddress.trim();
        if (trimmedAddress.length() > 50) {
            trimmedAddress = trimmedAddress.substring(0, 50);
        }
        experience.setCompany_addr(trimmedAddress);

        experience.setGross_salary(employerDTO.getGrossSalaryPerMonth() != null ? employerDTO.getGrossSalaryPerMonth() : 0);
        experience.setIs_active(1);

        // If preChaitanyaId is null or 0, set it to null (not 0)
        Integer preChaitanyaId = employerDTO.getPreChaitanyaId();
        experience.setPre_chaitanya_id((preChaitanyaId != null && preChaitanyaId > 0) ? preChaitanyaId : null);

        return experience;
    }

    /**
     * Helper method to create Qualification entity
     */
    public EmpQualification createQualificationEntity(QualificationDTO.QualificationDetailsDTO qualDTO, Employee employee) {
        EmpQualification empQual = new EmpQualification();
        empQual.setEmp_id(employee);
        empQual.setPassedout_year(qualDTO.getPassedOutYear());
        empQual.setSpecialization(qualDTO.getSpecialization());
        empQual.setUniversity(qualDTO.getUniversity());
        empQual.setInstitute(qualDTO.getInstitute());

        if (qualDTO.getQualificationId() != null) {
            empQual.setQualification_id(qualificationRepository.findById(qualDTO.getQualificationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Qualification not found")));
        }

        if (qualDTO.getQualificationDegreeId() != null) {
            empQual.setQualification_degree_id(qualificationDegreeRepository.findById(qualDTO.getQualificationDegreeId())
                    .orElseThrow(() -> new ResourceNotFoundException("QualificationDegree not found")));
        }

        empQual.setIs_active(1);

        return empQual;
    }

    /**
     * Helper method to create Document entity
     */
    public EmpDocuments createDocumentEntity(DocumentDTO.DocumentDetailsDTO docDTO, Employee employee) {
        EmpDocuments doc = new EmpDocuments();
        doc.setEmp_id(employee);
        doc.setDoc_path(docDTO.getDocPath());

        // Set ssc_no ONLY if doc_type_id = 1 (SSC document type)
        if (docDTO.getDocTypeId() != null && docDTO.getDocTypeId() == 1) {
            doc.setSsc_no(docDTO.getSscNo());
        } else {
            doc.setSsc_no(null); // Don't save ssc_no for other document types
        }

        doc.setIs_verified(docDTO.getIsVerified() != null && docDTO.getIsVerified() ? 1 : 0);
        doc.setIs_active(1);

        if (docDTO.getDocTypeId() != null) {
            doc.setEmp_doc_type_id(empDocTypeRepository.findById(docDTO.getDocTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("DocumentType not found")));
        } else {
            throw new ResourceNotFoundException("Document Type ID is required (NOT NULL column)");
        }

        return doc;
    }

    /**
     * Helper method to create Family Group Photo document entity
     * Family Group Photo is found by document name "Family Group Photo"
     */
    public EmpDocuments createFamilyGroupPhotoDocument(String familyGroupPhotoPath, Employee employee) {
        EmpDocuments doc = new EmpDocuments();
        doc.setEmp_id(employee);
        doc.setDoc_path(familyGroupPhotoPath);
        doc.setSsc_no(null); // Family Group Photo doesn't have SSC number
        doc.setIs_verified(0); // Default: not verified, HR will verify later
        doc.setIs_active(1);

        // Set document type to Family Group Photo by name (doc_name = "Family Group Photo")
        doc.setEmp_doc_type_id(empDocTypeRepository.findByDocNameAndIsActive("Family Group Photo", 1)
                .orElseThrow(() -> new ResourceNotFoundException("Family Group Photo document type not found or inactive in document type master")));

        return doc;
    }

    /**
     * Helper method to create Address entity
     */
    public EmpaddressInfo createAddressEntity(AddressInfoDTO.AddressDTO addressDTO, Employee employee, String addressType) {
        EmpaddressInfo address = new EmpaddressInfo();
        address.setAddrs_type(addressType);
        address.setHouse_no(addressDTO.getAddressLine1());
        address.setLandmark(addressDTO.getAddressLine2() + " " + (addressDTO.getAddressLine3() != null ? addressDTO.getAddressLine3() : ""));
        address.setPostal_code(addressDTO.getPin());

        // Note: emrg_contact_no column does NOT exist in sce_emp_addrs table
        // Removed to prevent SQL errors
        // address.setEmrg_contact_no(Long.parseLong(addressDTO.getPhoneNumber() != null ? addressDTO.getPhoneNumber() : "0"));

        address.setIs_active(1);
        address.setEmp_id(employee);

        if (addressDTO.getCountryId() != null) {
            address.setCountry_id(countryRepository.findById(addressDTO.getCountryId())
                    .orElseThrow(() -> new ResourceNotFoundException("Country not found")));
        } else {
            throw new ResourceNotFoundException("Country ID is required (NOT NULL column)");
        }

        if (addressDTO.getStateId() != null) {
            address.setState_id(stateRepository.findById(addressDTO.getStateId())
                    .orElseThrow(() -> new ResourceNotFoundException("State not found")));
        } else {
            throw new ResourceNotFoundException("State ID is required (NOT NULL column)");
        }

        if (addressDTO.getCityId() != null) {
            address.setCity_id(cityRepository.findById(addressDTO.getCityId())
                    .orElseThrow(() -> new ResourceNotFoundException("City not found")));
        } else {
            throw new ResourceNotFoundException("City ID is required (NOT NULL column)");
        }

        return address;
    }

    /**
     * Helper method to create Family Member entity
     */
    public EmpFamilyDetails createFamilyMemberEntity(FamilyInfoDTO.FamilyMemberDTO memberDTO, Employee employee) {
        EmpFamilyDetails familyMember = new EmpFamilyDetails();

        familyMember.setEmp_id(employee);
        familyMember.setFirst_name(memberDTO.getFirstName());
        familyMember.setLast_name(memberDTO.getLastName());
        familyMember.setIs_late(memberDTO.getIsLate() != null && memberDTO.getIsLate() ? "Y" : "N");
        familyMember.setOccupation(memberDTO.getOccupation());
        familyMember.setNationality(memberDTO.getNationality());
        familyMember.setIs_active(1);
        familyMember.setDate_of_birth(memberDTO.getDateOfBirth());

        if (memberDTO.getIsDependent() != null) {
            familyMember.setIs_dependent(memberDTO.getIsDependent() ? 1 : 0);
        } else {
            familyMember.setIs_dependent(null);
        }

        if (memberDTO.getRelationId() != null) {
            familyMember.setRelation_id(relationRepository.findById(memberDTO.getRelationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Relation not found")));
        } else {
            throw new ResourceNotFoundException("Relation ID is required (NOT NULL column)");
        }

        Integer genderIdToUse;

        if (memberDTO.getRelationId() != null) {
            if (memberDTO.getRelationId() == 1) {
                // Father - gender is automatically set to Male (1), ignore genderId from DTO if sent
                genderIdToUse = 1;
                if (memberDTO.getGenderId() != null) {
                    logger.debug("Ignoring genderId {} from DTO for Father (relationId=1). Auto-setting to Male (1).", memberDTO.getGenderId());
                }
            } else if (memberDTO.getRelationId() == 2) {
                // Mother - gender is automatically set to Female (2), ignore genderId from DTO if sent
                genderIdToUse = 2;
                if (memberDTO.getGenderId() != null) {
                    logger.debug("Ignoring genderId {} from DTO for Mother (relationId=2). Auto-setting to Female (2).", memberDTO.getGenderId());
                }
            } else {
                // For other relations, use genderId from DTO (required)
                genderIdToUse = memberDTO.getGenderId();
            }
        } else {
            genderIdToUse = memberDTO.getGenderId();
        }

        if (genderIdToUse != null) {
            final Integer finalGenderId = genderIdToUse;
            familyMember.setGender_id(genderRepository.findById(finalGenderId)
                    .orElseThrow(() -> new ResourceNotFoundException("Gender not found with ID: " + finalGenderId)));
        } else {
            throw new ResourceNotFoundException("Gender ID is required (NOT NULL column). For Father/Mother it's auto-set, for others please provide genderId.");
        }

        if (memberDTO.getBloodGroupId() != null) {
            familyMember.setBlood_group_id(bloodGroupRepository.findByIdAndIsActive(memberDTO.getBloodGroupId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active BloodGroup not found with ID: " + memberDTO.getBloodGroupId())));
        } else {
            throw new ResourceNotFoundException("BloodGroup ID is required (NOT NULL column)");
        }

        // Set is_sri_chaitanya_emp (required NOT NULL, use value from DTO or default to 0 = No)
        Integer isSriChaitanyaEmpValue = 0;
        if (memberDTO.getIsSriChaitanyaEmp() != null) {
            isSriChaitanyaEmpValue = memberDTO.getIsSriChaitanyaEmp() ? 1 : 0;
        }
        familyMember.setIs_sri_chaitanya_emp(isSriChaitanyaEmpValue);

        // If is_sri_chaitanya_emp is true, parent_emp_id is MANDATORY
        if (isSriChaitanyaEmpValue == 1) {
            if (memberDTO.getParentEmpId() == null || memberDTO.getParentEmpId() <= 0) {
                throw new ResourceNotFoundException(
                        "parentEmpId is required when isSriChaitanyaEmp is true. Please provide a valid parent employee ID.");
            }
            // Find and set parent employee
            Employee parentEmployee = employeeRepository.findById(memberDTO.getParentEmpId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Parent Employee not found with ID: " + memberDTO.getParentEmpId() +
                                    ". parentEmpId is required when isSriChaitanyaEmp is true."));
            familyMember.setParent_emp_id(parentEmployee);
        } else {
            // Optional - can be null if not Sri Chaitanya employee
            if (memberDTO.getParentEmpId() != null && memberDTO.getParentEmpId() > 0) {
                Employee parentEmployee = employeeRepository.findById(memberDTO.getParentEmpId())
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Parent Employee not found with ID: " + memberDTO.getParentEmpId()));
                familyMember.setParent_emp_id(parentEmployee);
            }
        }

        // Set email (optional)
        familyMember.setEmail(memberDTO.getEmail());

        // Set contact_no (optional) - convert String to Long
        if (memberDTO.getPhoneNumber() != null && !memberDTO.getPhoneNumber().trim().isEmpty()) {
            try {
                familyMember.setContact_no(Long.parseLong(memberDTO.getPhoneNumber()));
            } catch (NumberFormatException e) {
                throw new ResourceNotFoundException(
                        "Invalid phone number format for family member: " + memberDTO.getPhoneNumber() +
                                ". Phone number must be numeric.");
            }
        }

        return familyMember;
    }

    /**
     * Prepare Address entities WITHOUT saving
     * Returns a list of address entities (Current and/or Permanent)
     */
    public List<EmpaddressInfo> prepareAddressEntities(AddressInfoDTO addressInfo, Employee employee) {
        List<EmpaddressInfo> addressList = new ArrayList<>();

        if (addressInfo == null) return addressList;

        if (addressInfo.getCurrentAddress() != null) {
            EmpaddressInfo currentAddr = createAddressEntity(addressInfo.getCurrentAddress(), employee, "CURR");
            addressList.add(currentAddr);
        }

        if (!Boolean.TRUE.equals(addressInfo.getPermanentAddressSameAsCurrent())) {
            if (addressInfo.getPermanentAddress() != null) {
                EmpaddressInfo permanentAddr = createAddressEntity(addressInfo.getPermanentAddress(), employee, "PERM");
                addressList.add(permanentAddr);
            }
        }

        return addressList;
    }

    /**
     * Prepare Family entities WITHOUT saving
     * Returns a list of family member entities
     */
    public List<EmpFamilyDetails> prepareFamilyEntities(FamilyInfoDTO familyInfo, Employee employee) {
        List<EmpFamilyDetails> familyList = new ArrayList<>();

        if (familyInfo == null || familyInfo.getFamilyMembers() == null || familyInfo.getFamilyMembers().isEmpty()) {
            return familyList;
        }

        for (FamilyInfoDTO.FamilyMemberDTO memberDTO : familyInfo.getFamilyMembers()) {
            if (memberDTO != null) {
                EmpFamilyDetails familyMember = createFamilyMemberEntity(memberDTO, employee);
                familyList.add(familyMember);
            }
        }

        return familyList;
    }

    /**
     * Prepare Experience entities WITHOUT saving
     * Returns a list of experience entities
     */
    public List<EmpExperienceDetails> prepareExperienceEntities(PreviousEmployerInfoDTO previousEmployerInfo, Employee employee) {
        List<EmpExperienceDetails> experienceList = new ArrayList<>();

        if (previousEmployerInfo == null || previousEmployerInfo.getPreviousEmployers() == null
                || previousEmployerInfo.getPreviousEmployers().isEmpty()) {
            return experienceList;
        }

        for (PreviousEmployerInfoDTO.EmployerDetailsDTO employer : previousEmployerInfo.getPreviousEmployers()) {
            if (employer != null) {
                EmpExperienceDetails experience = createExperienceEntity(employer, employee);
                experienceList.add(experience);
            }
        }

        return experienceList;
    }

    /**
     * Prepare Qualification entities WITHOUT saving
     * Returns a list of qualification entities
     */
    public List<EmpQualification> prepareQualificationEntities(QualificationDTO qualification, Employee employee) {
        List<EmpQualification> qualificationList = new ArrayList<>();

        if (qualification == null || qualification.getQualifications() == null || qualification.getQualifications().isEmpty()) {
            return qualificationList;
        }

        for (QualificationDTO.QualificationDetailsDTO qualDTO : qualification.getQualifications()) {
            if (qualDTO != null) {
                EmpQualification empQual = createQualificationEntity(qualDTO, employee);
                qualificationList.add(empQual);
            }
        }

        return qualificationList;
    }

    /**
     * Prepare Document entities WITHOUT saving
     * Returns a list of document entities
     */
    public List<EmpDocuments> prepareDocumentEntities(DocumentDTO documents, Employee employee) {
        List<EmpDocuments> documentList = new ArrayList<>();

        if (documents == null || documents.getDocuments() == null || documents.getDocuments().isEmpty()) {
            return documentList;
        }

        for (DocumentDTO.DocumentDetailsDTO docDTO : documents.getDocuments()) {
            if (docDTO != null) {
                EmpDocuments doc = createDocumentEntity(docDTO, employee);
                documentList.add(doc);
            }
        }

        return documentList;
    }

    /**
     * Update or create Address entities - overwrites existing records
     * When permanentAddressSameAsCurrent = true, only CURR address is saved and PERM is marked inactive
     */
    public void updateOrCreateAddressEntities(List<EmpaddressInfo> newAddresses, Employee employee, AddressInfoDTO addressInfo) {
        int empId = employee.getEmp_id();

        List<EmpaddressInfo> existingAddresses = empaddressInfoRepository.findAll().stream()
                .filter(addr -> addr.getEmp_id() != null && addr.getEmp_id().getEmp_id() == empId && addr.getIs_active() == 1)
                .collect(Collectors.toList());

        // Process new addresses - match by address type (CURR/PERM) instead of index
        for (EmpaddressInfo newAddr : newAddresses) {
            newAddr.setEmp_id(employee);
            newAddr.setIs_active(1);

            // Find existing address with same type (CURR or PERM)
            Optional<EmpaddressInfo> existingByType = existingAddresses.stream()
                    .filter(addr -> addr.getAddrs_type() != null &&
                            addr.getAddrs_type().equals(newAddr.getAddrs_type()))
                    .findFirst();

            if (existingByType.isPresent()) {
                // Update existing record with same type
                EmpaddressInfo existing = existingByType.get();
                updateAddressFields(existing, newAddr);
                empaddressInfoRepository.save(existing);
                existingAddresses.remove(existing); // Remove from list so it won't be marked inactive
                logger.debug("Updated existing EmpaddressInfo (type: {}) for employee (emp_id: {})",
                        newAddr.getAddrs_type(), empId);
            } else {
                // Create new record
                empaddressInfoRepository.save(newAddr);
                logger.debug("Created new EmpaddressInfo (type: {}) for employee (emp_id: {})",
                        newAddr.getAddrs_type(), empId);
            }
        }

        // CRITICAL: If permanentAddressSameAsCurrent = true, explicitly mark any PERM addresses as inactive
        // This ensures only CURR address is active when permanent address is same as current
        int permInactiveCount = 0;
        if (addressInfo != null && Boolean.TRUE.equals(addressInfo.getPermanentAddressSameAsCurrent())) {
            for (EmpaddressInfo existingAddr : existingAddresses) {
                if ("PERM".equals(existingAddr.getAddrs_type())) {
                    existingAddr.setIs_active(0);
                    empaddressInfoRepository.save(existingAddr);
                    permInactiveCount++;
                    logger.debug("Marked PERM EmpaddressInfo as inactive (permanentAddressSameAsCurrent=true) for employee (emp_id: {})", empId);
                }
            }
            // Remove PERM addresses from the list so they won't be processed again
            existingAddresses.removeIf(addr -> "PERM".equals(addr.getAddrs_type()));
        }

        // Mark any remaining existing addresses as inactive (these are addresses that weren't in new list)
        for (EmpaddressInfo remainingAddr : existingAddresses) {
            remainingAddr.setIs_active(0);
            empaddressInfoRepository.save(remainingAddr);
            logger.debug("Marked EmpaddressInfo (type: {}) as inactive for employee (emp_id: {})",
                    remainingAddr.getAddrs_type(), empId);
        }

        int totalInactiveCount = existingAddresses.size() + permInactiveCount;
        logger.info("Updated/Created {} address records for employee (emp_id: {}). permanentAddressSameAsCurrent={}, Marked {} as inactive ({} PERM + {} others).",
                newAddresses.size(), empId,
                addressInfo != null ? addressInfo.getPermanentAddressSameAsCurrent() : false,
                totalInactiveCount, permInactiveCount, existingAddresses.size());
    }

    /**
     * Update or create Family entities - overwrites existing records
     */
    public void updateOrCreateFamilyEntities(List<EmpFamilyDetails> newFamily, Employee employee) {
        int empId = employee.getEmp_id();

        List<EmpFamilyDetails> existingFamily = empFamilyDetailsRepository.findAll().stream()
                .filter(fam -> fam.getEmp_id() != null && fam.getEmp_id().getEmp_id() == empId && fam.getIs_active() == 1)
                .collect(Collectors.toList());

        int maxSize = Math.max(newFamily.size(), existingFamily.size());

        for (int i = 0; i < maxSize; i++) {
            if (i < newFamily.size()) {
                EmpFamilyDetails newFam = newFamily.get(i);
                newFam.setEmp_id(employee);
                newFam.setIs_active(1);

                if (i < existingFamily.size()) {
                    // Update existing record
                    EmpFamilyDetails existing = existingFamily.get(i);
                    updateFamilyFields(existing, newFam);
                    empFamilyDetailsRepository.save(existing);
                    logger.debug("Updated existing EmpFamilyDetails[{}] for employee (emp_id: {})", i, empId);
                } else {
                    // Create new record
                    empFamilyDetailsRepository.save(newFam);
                    logger.debug("Created new EmpFamilyDetails[{}] for employee (emp_id: {})", i, empId);
                }
            } else if (i < existingFamily.size()) {
                // Mark extra existing records as inactive
                existingFamily.get(i).setIs_active(0);
                empFamilyDetailsRepository.save(existingFamily.get(i));
                logger.debug("Marked EmpFamilyDetails[{}] as inactive for employee (emp_id: {})", i, empId);
            }
        }

        logger.info("Updated/Created {} family records for employee (emp_id: {})", newFamily.size(), empId);
    }

    /**
     * Update or create Experience entities - overwrites existing records
     */
    public void updateOrCreateExperienceEntities(List<EmpExperienceDetails> newExperience, Employee employee) {
        int empId = employee.getEmp_id();

        List<EmpExperienceDetails> existingExperience = empExperienceDetailsRepository.findAll().stream()
                .filter(exp -> exp.getEmployee_id() != null && exp.getEmployee_id().getEmp_id() == empId && exp.getIs_active() == 1)
                .collect(Collectors.toList());

        int maxSize = Math.max(newExperience.size(), existingExperience.size());

        for (int i = 0; i < maxSize; i++) {
            if (i < newExperience.size()) {
                EmpExperienceDetails newExp = newExperience.get(i);
                newExp.setEmployee_id(employee);
                newExp.setIs_active(1);

                if (i < existingExperience.size()) {
                    // Update existing record
                    EmpExperienceDetails existing = existingExperience.get(i);
                    updateExperienceFields(existing, newExp);
                    empExperienceDetailsRepository.save(existing);
                    logger.debug("Updated existing EmpExperienceDetails[{}] for employee (emp_id: {})", i, empId);
                } else {
                    // Create new record
                    empExperienceDetailsRepository.save(newExp);
                    logger.debug("Created new EmpExperienceDetails[{}] for employee (emp_id: {})", i, empId);
                }
            } else if (i < existingExperience.size()) {
                // Mark extra existing records as inactive
                existingExperience.get(i).setIs_active(0);
                empExperienceDetailsRepository.save(existingExperience.get(i));
                logger.debug("Marked EmpExperienceDetails[{}] as inactive for employee (emp_id: {})", i, empId);
            }
        }

        logger.info("Updated/Created {} experience records for employee (emp_id: {})", newExperience.size(), empId);
    }

    /**
     * Update or create Qualification entities - overwrites existing records
     */
    public void updateOrCreateQualificationEntities(List<EmpQualification> newQualification, Employee employee) {
        int empId = employee.getEmp_id();

        List<EmpQualification> existingQualification = empQualificationRepository.findAll().stream()
                .filter(qual -> qual.getEmp_id() != null && qual.getEmp_id().getEmp_id() == empId && qual.getIs_active() == 1)
                .collect(Collectors.toList());

        int maxSize = Math.max(newQualification.size(), existingQualification.size());

        for (int i = 0; i < maxSize; i++) {
            if (i < newQualification.size()) {
                EmpQualification newQual = newQualification.get(i);
                newQual.setEmp_id(employee);
                newQual.setIs_active(1);

                if (i < existingQualification.size()) {
                    // Update existing record
                    EmpQualification existing = existingQualification.get(i);
                    updateQualificationFields(existing, newQual);
                    empQualificationRepository.save(existing);
                    logger.debug("Updated existing EmpQualification[{}] for employee (emp_id: {})", i, empId);
                } else {
                    // Create new record
                    empQualificationRepository.save(newQual);
                    logger.debug("Created new EmpQualification[{}] for employee (emp_id: {})", i, empId);
                }
            } else if (i < existingQualification.size()) {
                // Mark extra existing records as inactive
                existingQualification.get(i).setIs_active(0);
                empQualificationRepository.save(existingQualification.get(i));
                logger.debug("Marked EmpQualification[{}] as inactive for employee (emp_id: {})", i, empId);
            }
        }

        logger.info("Updated/Created {} qualification records for employee (emp_id: {})", newQualification.size(), empId);
    }

    /**
     * Update or create Document entities - overwrites existing records
     */
    public void updateOrCreateDocumentEntities(List<EmpDocuments> newDocuments, Employee employee) {
        int empId = employee.getEmp_id();

        List<EmpDocuments> existingDocuments = empDocumentsRepository.findAll().stream()
                .filter(doc -> doc.getEmp_id() != null && doc.getEmp_id().getEmp_id() == empId && doc.getIs_active() == 1)
                .collect(Collectors.toList());

        int maxSize = Math.max(newDocuments.size(), existingDocuments.size());

        for (int i = 0; i < maxSize; i++) {
            if (i < newDocuments.size()) {
                EmpDocuments newDoc = newDocuments.get(i);
                newDoc.setEmp_id(employee);
                newDoc.setIs_active(1);

                if (i < existingDocuments.size()) {
                    // Update existing record
                    EmpDocuments existing = existingDocuments.get(i);
                    updateDocumentFields(existing, newDoc);
                    empDocumentsRepository.save(existing);
                    logger.debug("Updated existing EmpDocuments[{}] for employee (emp_id: {})", i, empId);
                } else {
                    // Create new record
                    empDocumentsRepository.save(newDoc);
                    logger.debug("Created new EmpDocuments[{}] for employee (emp_id: {})", i, empId);
                }
            } else if (i < existingDocuments.size()) {
                // Mark extra existing records as inactive
                existingDocuments.get(i).setIs_active(0);
                empDocumentsRepository.save(existingDocuments.get(i));
                logger.debug("Marked EmpDocuments[{}] as inactive for employee (emp_id: {})", i, empId);
            }
        }

        logger.info("Updated/Created {} document records for employee (emp_id: {})", newDocuments.size(), empId);
    }

    /**
     * Update or create Bank entities - overwrites existing records
     */
    public void updateOrCreateBankEntities(List<BankDetails> newBanks, Employee employee) {
        int empId = employee.getEmp_id();

        List<BankDetails> existingBanks = bankDetailsRepository.findByEmpIdAndIsActive(empId, 1);

        int maxSize = Math.max(newBanks.size(), existingBanks.size());

        for (int i = 0; i < maxSize; i++) {
            if (i < newBanks.size()) {
                BankDetails newBank = newBanks.get(i);
                newBank.setEmpId(employee);
                newBank.setIsActive(1);

                if (i < existingBanks.size()) {
                    // Update existing record
                    BankDetails existing = existingBanks.get(i);
                    updateBankFields(existing, newBank);
                    bankDetailsRepository.save(existing);
                    logger.debug("Updated existing BankDetails[{}] for employee (emp_id: {})", i, empId);
                } else {
                    // Create new record
                    bankDetailsRepository.save(newBank);
                    logger.debug("Created new BankDetails[{}] for employee (emp_id: {})", i, empId);
                }
            } else if (i < existingBanks.size()) {
                // Mark extra existing records as inactive
                existingBanks.get(i).setIsActive(0);
                bankDetailsRepository.save(existingBanks.get(i));
                logger.debug("Marked BankDetails[{}] as inactive for employee (emp_id: {})", i, empId);
            }
        }

        logger.info("Updated/Created {} bank records for employee (emp_id: {})", newBanks.size(), empId);
    }

    /**
     * Helper methods to update entity fields
     * These methods are public so they can be used by EmployeeService and EmployeeOnboardingService
     */
    public void updateAddressFields(EmpaddressInfo target, EmpaddressInfo source) {
        target.setAddrs_type(source.getAddrs_type());
        target.setCountry_id(source.getCountry_id());
        target.setState_id(source.getState_id());
        target.setCity_id(source.getCity_id());
        target.setPostal_code(source.getPostal_code());
        target.setHouse_no(source.getHouse_no());
        target.setLandmark(source.getLandmark());
        target.setIs_active(source.getIs_active());
    }

    public void updateFamilyFields(EmpFamilyDetails target, EmpFamilyDetails source) {
        target.setFirst_name(source.getFirst_name());
        target.setLast_name(source.getLast_name());
        target.setDate_of_birth(source.getDate_of_birth());
        target.setGender_id(source.getGender_id());
        target.setRelation_id(source.getRelation_id());
        target.setBlood_group_id(source.getBlood_group_id());
        target.setNationality(source.getNationality());
        target.setOccupation(source.getOccupation());
        target.setIs_dependent(source.getIs_dependent());
        target.setIs_late(source.getIs_late());
        target.setIs_sri_chaitanya_emp(source.getIs_sri_chaitanya_emp());
        target.setParent_emp_id(source.getParent_emp_id()); // CRITICAL: Update parent_emp_id
        target.setEmail(source.getEmail());
        target.setContact_no(source.getContact_no());
        target.setIs_active(source.getIs_active());
    }

    public void updateExperienceFields(EmpExperienceDetails target, EmpExperienceDetails source) {
        target.setPre_organigation_name(source.getPre_organigation_name());
        target.setDate_of_join(source.getDate_of_join()); // CRITICAL: Update date_of_join
        target.setDate_of_leave(source.getDate_of_leave()); // CRITICAL: Update date_of_leave
        target.setDesignation(source.getDesignation());
        target.setLeaving_reason(source.getLeaving_reason()); // CRITICAL: Update leaving_reason
        target.setNature_of_duties(source.getNature_of_duties());
        target.setCompany_addr(source.getCompany_addr());
        target.setGross_salary(source.getGross_salary());
        target.setPre_chaitanya_id(source.getPre_chaitanya_id());
        target.setIs_active(source.getIs_active());
    }

    public void updateQualificationFields(EmpQualification target, EmpQualification source) {
        target.setQualification_id(source.getQualification_id());
        target.setQualification_degree_id(source.getQualification_degree_id());
        target.setUniversity(source.getUniversity());
        target.setInstitute(source.getInstitute());
        target.setPassedout_year(source.getPassedout_year());
        target.setSpecialization(source.getSpecialization());
        target.setIs_active(source.getIs_active());
    }

    public void updateDocumentFields(EmpDocuments target, EmpDocuments source) {
        target.setEmp_doc_type_id(source.getEmp_doc_type_id());
        target.setDoc_path(source.getDoc_path());
        target.setSsc_no(source.getSsc_no());
        target.setIs_verified(source.getIs_verified());
        target.setIs_active(source.getIs_active());
    }

    public void updateBankFields(BankDetails target, BankDetails source) {
        target.setEmpPaymentType(source.getEmpPaymentType());
        target.setBankHolderName(source.getBankHolderName());
        target.setAccNo(source.getAccNo());
        target.setIfscCode(source.getIfscCode());
        target.setNetPayable(source.getNetPayable());
        target.setBankName(source.getBankName());
        target.setBankBranch(source.getBankBranch());
        target.setAccType(source.getAccType());
        target.setBankStatementChequePath(source.getBankStatementChequePath()); // Update bank statement/cheque path
        target.setIsActive(source.getIsActive());
    }

    /**
     * Prepare Employee entity WITHOUT saving (no ID consumed)
     * This allows validation before ID generation
     */
    public Employee prepareEmployeeEntity(BasicInfoDTO basicInfo) {
        if (basicInfo == null) {
            throw new ResourceNotFoundException("Basic Info is required");
        }

        Employee employee = new Employee();
        employee.setFirst_name(basicInfo.getFirstName());
        employee.setLast_name(basicInfo.getLastName());
        employee.setDate_of_join(basicInfo.getDateOfJoin());
        employee.setPrimary_mobile_no(basicInfo.getPrimaryMobileNo());

        // Email is not set to Employee entity - it goes to EmpDetails.personal_email only
        employee.setEmail(null);

        if (basicInfo.getTotalExperience() != null) {
            employee.setTotal_experience(basicInfo.getTotalExperience().doubleValue());
        }

        employee.setIs_active(1);
        employee.setStatus("ACTIVE");

        // Set tempPayrollId if provided (validated in validateOnboardingData)
        if (basicInfo.getTempPayrollId() != null && !basicInfo.getTempPayrollId().trim().isEmpty()) {
            employee.setTempPayrollId(basicInfo.getTempPayrollId());
        }

        if (basicInfo.getCreatedBy() != null && basicInfo.getCreatedBy() > 0) {
            employee.setCreated_by(basicInfo.getCreatedBy());
        } else {
            employee.setCreated_by(1);
        }

        if (basicInfo.getCampusId() != null) {
            employee.setCampus_id(campusRepository.findByCampusIdAndIsActive(basicInfo.getCampusId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Campus not found with ID: " + basicInfo.getCampusId())));
        }

        if (basicInfo.getGenderId() != null) {
            employee.setGender(genderRepository.findByIdAndIsActive(basicInfo.getGenderId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Gender not found")));
        }

        if (basicInfo.getDesignationId() != null) {
            employee.setDesignation(designationRepository.findByIdAndIsActive(basicInfo.getDesignationId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Designation not found")));
        }

        if (basicInfo.getDepartmentId() != null) {
            employee.setDepartment(departmentRepository.findByIdAndIsActive(basicInfo.getDepartmentId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Department not found")));
        }

        if (basicInfo.getCategoryId() != null) {
            employee.setCategory(categoryRepository.findByIdAndIsActive(basicInfo.getCategoryId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Category not found")));
        }

        if (basicInfo.getEmpTypeId() != null) {
            employee.setEmployee_type_id(employeeTypeRepository.findByIdAndIsActive(basicInfo.getEmpTypeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active EmployeeType not found")));
        }

        if (basicInfo.getEmpWorkModeId() != null) {
            employee.setWorkingMode_id(workingModeRepository.findByIdAndIsActive(basicInfo.getEmpWorkModeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active WorkingMode not found")));
        }

        if (basicInfo.getJoinTypeId() != null) {
            employee.setJoin_type_id(joiningAsRepository.findByIdAndIsActive(basicInfo.getJoinTypeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active JoiningAs not found")));

            // If joinTypeId = 3 (Replacement), replacedByEmpId is MANDATORY
            if (basicInfo.getJoinTypeId() == 3) {
                if (basicInfo.getReplacedByEmpId() == null || basicInfo.getReplacedByEmpId() <= 0) {
                    throw new ResourceNotFoundException(
                            "replacedByEmpId is required when joinTypeId is 3 (Replacement). Please provide a valid replacement employee ID.");
                }
            }

            if (basicInfo.getJoinTypeId() == 4) {
                if (basicInfo.getContractStartDate() != null) {
                    employee.setContract_start_date(basicInfo.getContractStartDate());
                } else {
                    employee.setContract_start_date(basicInfo.getDateOfJoin());
                }

                if (basicInfo.getContractEndDate() != null) {
                    employee.setContract_end_date(basicInfo.getContractEndDate());
                } else {
                    java.sql.Date startDate = basicInfo.getContractStartDate() != null ?
                            basicInfo.getContractStartDate() : basicInfo.getDateOfJoin();
                    if (startDate != null) {
                        long oneYearInMillis = 365L * 24 * 60 * 60 * 1000;
                        java.util.Date endDateUtil = new java.util.Date(startDate.getTime() + oneYearInMillis);
                        employee.setContract_end_date(new java.sql.Date(endDateUtil.getTime()));
                    }
                }
            }
        }

        if (basicInfo.getModeOfHiringId() != null) {
            employee.setModeOfHiring_id(modeOfHiringRepository.findByIdAndIsActive(basicInfo.getModeOfHiringId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active ModeOfHiring not found")));
        }

        // IMPORTANT: Set initial app status to "Pending at DO" when employee is onboarded
        // This is the ONLY status that should be set during onboarding - no other status is allowed
        // All new employees must start with "Pending at DO" status
        EmployeeCheckListStatus pendingAtDOStatus = employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")
                .orElseThrow(() -> new ResourceNotFoundException("EmployeeCheckListStatus with name 'Pending at DO' not found"));

        employee.setEmp_check_list_status_id(pendingAtDOStatus);

        logger.info("Set initial app status to 'Pending at DO' (ID: {}) for new employee - This is the only status allowed during onboarding",
                pendingAtDOStatus.getEmp_app_status_id());

        // Handle referenceEmpId - treat 0 as null (optional field)
        if (basicInfo.getReferenceEmpId() != null && basicInfo.getReferenceEmpId() > 0) {
            employee.setEmployee_reference(employeeRepository.findByIdAndIs_active(basicInfo.getReferenceEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reference Employee not found with ID: " + basicInfo.getReferenceEmpId())));
        } else {
            employee.setEmployee_reference(null);
        }

        // Handle hiredByEmpId - treat 0 as null (optional field)
        if (basicInfo.getHiredByEmpId() != null && basicInfo.getHiredByEmpId() > 0) {
            employee.setEmployee_hired(employeeRepository.findByIdAndIs_active(basicInfo.getHiredByEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Hired By Employee not found with ID: " + basicInfo.getHiredByEmpId())));
        } else {
            employee.setEmployee_hired(null);
        }

        // Handle managerId - treat 0 as null (optional field)
        if (basicInfo.getManagerId() != null && basicInfo.getManagerId() > 0) {
            employee.setEmployee_manager_id(employeeRepository.findByIdAndIs_active(basicInfo.getManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Manager not found with ID: " + basicInfo.getManagerId())));
        } else {
            employee.setEmployee_manager_id(null);
        }

        // Handle reportingManagerId - treat 0 as null (optional field)
        if (basicInfo.getReportingManagerId() != null && basicInfo.getReportingManagerId() > 0) {
            employee.setEmployee_reporting_id(employeeRepository.findByIdAndIs_active(basicInfo.getReportingManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reporting Manager not found with ID: " + basicInfo.getReportingManagerId())));
        } else {
            employee.setEmployee_reporting_id(null);
        }

        // Handle replacedByEmpId - mandatory if joinTypeId = 3, optional otherwise
        // Only inactive employees (is_active = 0) can be used as replacement
        if (basicInfo.getJoinTypeId() != null && basicInfo.getJoinTypeId() == 3) {
            // For joinTypeId = 3 (Replacement), replacedByEmpId is MANDATORY
            if (basicInfo.getReplacedByEmpId() == null || basicInfo.getReplacedByEmpId() <= 0) {
                throw new ResourceNotFoundException(
                        "replacedByEmpId is required when joinTypeId is 3 (Replacement). Please provide a valid replacement employee ID.");
            }

            employee.setEmployee_replaceby_id(employeeRepository.findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Inactive Replacement Employee not found with ID: " + basicInfo.getReplacedByEmpId() +
                                    ". Only inactive employees (is_active = 0) can be used as replacement when joinTypeId is 3 (Replacement).")));
        } else {
            // For other join types, replacedByEmpId is optional
            // Only inactive employees (is_active = 0) can be used as replacement
            if (basicInfo.getReplacedByEmpId() != null && basicInfo.getReplacedByEmpId() > 0) {
                employee.setEmployee_replaceby_id(employeeRepository.findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0)
                        .orElse(null));
            } else {
                employee.setEmployee_replaceby_id(null);
            }
        }

        return employee;
    }

    /**
     * Prepare EmpDetails entity WITHOUT saving
     */
    public EmpDetails prepareEmpDetailsEntity(BasicInfoDTO basicInfo, AddressInfoDTO addressInfo, Employee employee) {
        if (basicInfo == null) {
            throw new ResourceNotFoundException("Basic Info is required");
        }

        EmpDetails empDetails = new EmpDetails();
        empDetails.setEmployee_id(employee);
        empDetails.setAdhaar_name(basicInfo.getAdhaarName());
        empDetails.setDate_of_birth(basicInfo.getDateOfBirth());
        empDetails.setPersonal_email(basicInfo.getEmail());

        // Set emergency contact phone number from basicInfo (REQUIRED NOT NULL)
        if (basicInfo.getEmergencyPhNo() == null || basicInfo.getEmergencyPhNo().trim().isEmpty()) {
            throw new ResourceNotFoundException("Emergency contact phone number (emergencyPhNo) is required (NOT NULL column)");
        }

        empDetails.setEmergency_ph_no(basicInfo.getEmergencyPhNo().trim());

        // Set emergency contact relation ID from basicInfo (optional)
        if (basicInfo.getEmergencyRelationId() != null && basicInfo.getEmergencyRelationId() > 0) {
            empDetails.setRelation_id(relationRepository.findById(basicInfo.getEmergencyRelationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Emergency Relation not found with ID: " + basicInfo.getEmergencyRelationId())));
        } else {
            empDetails.setRelation_id(null); // Optional - can be null
        }

        empDetails.setAdhaar_no(basicInfo.getAadharNum());
        empDetails.setPancard_no(basicInfo.getPancardNum());
        empDetails.setAdhaar_enrolment_no(basicInfo.getAadharEnrolmentNum());
        empDetails.setPassout_year(0);
        empDetails.setIs_active(1);
        empDetails.setStatus("ACTIVE");

        if (basicInfo.getBloodGroupId() == null) {
            throw new ResourceNotFoundException("BloodGroup ID is required (NOT NULL column)");
        }

        empDetails.setBloodGroup_id(bloodGroupRepository.findByIdAndIsActive(basicInfo.getBloodGroupId(), 1)
                .orElseThrow(() -> new ResourceNotFoundException("Active BloodGroup not found with ID: " + basicInfo.getBloodGroupId())));

        if (basicInfo.getCasteId() == null) {
            throw new ResourceNotFoundException("Caste ID is required (NOT NULL column)");
        }

        empDetails.setCaste_id(casteRepository.findById(basicInfo.getCasteId())
                .orElseThrow(() -> new ResourceNotFoundException("Caste not found with ID: " + basicInfo.getCasteId())));

        if (basicInfo.getReligionId() == null) {
            throw new ResourceNotFoundException("Religion ID is required (NOT NULL column)");
        }

        empDetails.setReligion_id(relegionRepository.findById(basicInfo.getReligionId())
                .orElseThrow(() -> new ResourceNotFoundException("Religion not found with ID: " + basicInfo.getReligionId())));

        if (basicInfo.getMaritalStatusId() == null) {
            throw new ResourceNotFoundException("MaritalStatus ID is required (NOT NULL column)");
        }

        empDetails.setMarital_status_id(maritalStatusRepository.findByIdAndIsActive(basicInfo.getMaritalStatusId(), 1)
                .orElseThrow(() -> new ResourceNotFoundException("Active MaritalStatus not found with ID: " + basicInfo.getMaritalStatusId())));

        return empDetails;
    }

    /**
     * Prepare Bank entities WITHOUT saving
     */
    public List<BankDetails> prepareBankEntities(BankInfoDTO bankInfo, Employee employee) {
        List<BankDetails> bankList = new ArrayList<>();

        if (bankInfo == null) return bankList;

        EmpPaymentType paymentType = null;

        if (bankInfo.getPaymentTypeId() != null && bankInfo.getPaymentTypeId() > 0) {
            paymentType = empPaymentTypeRepository.findByIdAndIsActive(bankInfo.getPaymentTypeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Payment Type not found with ID: " + bankInfo.getPaymentTypeId()));
        }

        if (bankInfo.getPersonalAccount() != null) {
            BankDetails personalAccount = new BankDetails();
            personalAccount.setEmpId(employee);
            personalAccount.setAccType("PERSONAL");
            personalAccount.setBankName(bankInfo.getPersonalAccount().getBankName());
            // Bank branch is not required for personal accounts - leaving it null
            personalAccount.setBankBranch(null);
            personalAccount.setBankHolderName(bankInfo.getPersonalAccount().getAccountHolderName());
            // Set payment type only if salary account is NOT provided
            // If salary account exists, payment type should NOT be set for personal account
            if (bankInfo.getSalaryAccount() == null) {
                personalAccount.setEmpPaymentType(paymentType);
            } else {
                personalAccount.setEmpPaymentType(null);
            }

            if (bankInfo.getPersonalAccount().getAccountNo() != null) {
                try {
                    Long accNoLong = Long.parseLong(bankInfo.getPersonalAccount().getAccountNo());
                    personalAccount.setAccNo(accNoLong);
                } catch (NumberFormatException e) {
                    throw new ResourceNotFoundException("Invalid account number format. Account number must be numeric.");
                }
            } else {
                throw new ResourceNotFoundException("Account number is required (NOT NULL column)");
            }

            if (bankInfo.getPersonalAccount().getIfscCode() != null) {
                personalAccount.setIfscCode(bankInfo.getPersonalAccount().getIfscCode());
            } else {
                throw new ResourceNotFoundException("IFSC Code is required (NOT NULL column)");
            }

            personalAccount.setNetPayable(null);
            personalAccount.setIsActive(1);

            bankList.add(personalAccount);
        }

        if (bankInfo.getSalaryAccount() != null) {
            BankDetails salaryAccount = new BankDetails();
            salaryAccount.setEmpId(employee);
            salaryAccount.setAccType("SALARY");

            if (bankInfo.getBankBranchId() != null && bankInfo.getBankBranchId() > 0) {
                OrgBankBranch orgBankBranch = orgBankBranchRepository.findById(bankInfo.getBankBranchId())
                        .orElseThrow(() -> new ResourceNotFoundException("Organization Bank Branch not found with ID: " + bankInfo.getBankBranchId()));

                if (orgBankBranch.getBranch_name() != null && !orgBankBranch.getBranch_name().trim().isEmpty()) {
                    salaryAccount.setBankBranch(orgBankBranch.getBranch_name());
                }
            }

            salaryAccount.setEmpPaymentType(paymentType);

            if (bankInfo.getBankId() != null && bankInfo.getBankId() > 0) {
                OrgBank orgBank = orgBankRepository.findById(bankInfo.getBankId())
                        .orElseThrow(() -> new ResourceNotFoundException("Organization Bank not found with ID: " + bankInfo.getBankId()));

                if (orgBank.getBank_name() != null && !orgBank.getBank_name().trim().isEmpty()) {
                    salaryAccount.setBankName(orgBank.getBank_name());
                }

                if (bankInfo.getSalaryAccount().getIfscCode() != null && !bankInfo.getSalaryAccount().getIfscCode().trim().isEmpty()) {
                    salaryAccount.setIfscCode(bankInfo.getSalaryAccount().getIfscCode());
                } else if (orgBank.getIfsc_code() != null && !orgBank.getIfsc_code().trim().isEmpty()) {
                    salaryAccount.setIfscCode(orgBank.getIfsc_code());
                } else {
                    throw new ResourceNotFoundException("IFSC Code is required (NOT NULL column). Please provide IFSC code either in salary account or ensure it exists in Organization Bank.");
                }
            } else {
                if (bankInfo.getSalaryAccount().getIfscCode() != null && !bankInfo.getSalaryAccount().getIfscCode().trim().isEmpty()) {
                    salaryAccount.setIfscCode(bankInfo.getSalaryAccount().getIfscCode());
                } else {
                    throw new ResourceNotFoundException("IFSC Code is required (NOT NULL column)");
                }
            }

            if (bankInfo.getSalaryAccount().getAccountHolderName() != null && !bankInfo.getSalaryAccount().getAccountHolderName().trim().isEmpty()) {
                salaryAccount.setBankHolderName(bankInfo.getSalaryAccount().getAccountHolderName());
            } else {
                String employeeName = employee.getFirst_name() + " " + employee.getLast_name();
                salaryAccount.setBankHolderName(employeeName.trim());
            }

            if (bankInfo.getSalaryAccount().getAccountNo() != null) {
                try {
                    Long accNoLong = Long.parseLong(bankInfo.getSalaryAccount().getAccountNo());
                    salaryAccount.setAccNo(accNoLong);
                } catch (NumberFormatException e) {
                    throw new ResourceNotFoundException("Invalid account number format. Account number must be numeric.");
                }
            } else {
                throw new ResourceNotFoundException("Account number is required (NOT NULL column)");
            }

            salaryAccount.setNetPayable(null);
            salaryAccount.setIsActive(1);

            bankList.add(salaryAccount);
        }

        return bankList;
    }

    /**
     * Prepare Category Info updates WITHOUT saving
     */
    public void prepareCategoryInfoUpdates(CategoryInfoDTO categoryInfo, Employee employee) {
        if (categoryInfo == null) return;

        if (categoryInfo.getEmployeeTypeId() != null) {
            employee.setEmployee_type_id(employeeTypeRepository.findById(categoryInfo.getEmployeeTypeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Employee Type not found with ID: " + categoryInfo.getEmployeeTypeId())));
        }

        if (categoryInfo.getDepartmentId() != null) {
            employee.setDepartment(departmentRepository.findById(categoryInfo.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with ID: " + categoryInfo.getDepartmentId())));
        }

        if (categoryInfo.getDesignationId() != null) {
            employee.setDesignation(designationRepository.findById(categoryInfo.getDesignationId())
                    .orElseThrow(() -> new ResourceNotFoundException("Designation not found with ID: " + categoryInfo.getDesignationId())));
        }
    }

    /**
     * Update existing employee entity with new data from BasicInfoDTO
     * Preserves emp_id and other fields that shouldn't be changed
     */
    public void updateEmployeeEntity(Employee employee, BasicInfoDTO basicInfo) {
        if (basicInfo == null) {
            return;
        }

        logger.info("🔄 Updating employee entity (emp_id: {}) with new data", employee.getEmp_id());

        // Update basic fields
        if (basicInfo.getFirstName() != null && !basicInfo.getFirstName().trim().isEmpty()) {
            employee.setFirst_name(basicInfo.getFirstName());
        }

        if (basicInfo.getLastName() != null && !basicInfo.getLastName().trim().isEmpty()) {
            employee.setLast_name(basicInfo.getLastName());
        }

        if (basicInfo.getDateOfJoin() != null) {
            employee.setDate_of_join(basicInfo.getDateOfJoin());
        }

        if (basicInfo.getPrimaryMobileNo() != null && basicInfo.getPrimaryMobileNo() > 0) {
            employee.setPrimary_mobile_no(basicInfo.getPrimaryMobileNo());
        }

        // Email is not set to Employee entity - it goes to EmpDetails.personal_email only
        employee.setEmail(null);

        if (basicInfo.getTotalExperience() != null) {
            employee.setTotal_experience(basicInfo.getTotalExperience().doubleValue());
        }

        // Keep is_active and status as they are (don't reset)
        // employee.setIs_active(1); // Keep existing value
        // employee.setStatus("ACTIVE"); // Keep existing value

        // Update temp_payroll_id if provided (should already be set, but update anyway)
        if (basicInfo.getTempPayrollId() != null && !basicInfo.getTempPayrollId().trim().isEmpty()) {
            employee.setTempPayrollId(basicInfo.getTempPayrollId());
        }

        // Update created_by if provided, otherwise keep existing
        if (basicInfo.getCreatedBy() != null && basicInfo.getCreatedBy() > 0) {
            employee.setCreated_by(basicInfo.getCreatedBy());
        }

        // Update foreign key relationships
        if (basicInfo.getCampusId() != null) {
            employee.setCampus_id(campusRepository.findByCampusIdAndIsActive(basicInfo.getCampusId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Campus not found with ID: " + basicInfo.getCampusId())));
        }

        if (basicInfo.getGenderId() != null) {
            employee.setGender(genderRepository.findByIdAndIsActive(basicInfo.getGenderId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Gender not found")));
        }

        if (basicInfo.getDesignationId() != null) {
            employee.setDesignation(designationRepository.findByIdAndIsActive(basicInfo.getDesignationId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Designation not found")));
        }

        if (basicInfo.getDepartmentId() != null) {
            employee.setDepartment(departmentRepository.findByIdAndIsActive(basicInfo.getDepartmentId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Department not found")));
        }

        if (basicInfo.getCategoryId() != null) {
            employee.setCategory(categoryRepository.findByIdAndIsActive(basicInfo.getCategoryId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Category not found")));
        }

        if (basicInfo.getEmpTypeId() != null) {
            employee.setEmployee_type_id(employeeTypeRepository.findByIdAndIsActive(basicInfo.getEmpTypeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active EmployeeType not found")));
        }

        if (basicInfo.getEmpWorkModeId() != null) {
            employee.setWorkingMode_id(workingModeRepository.findByIdAndIsActive(basicInfo.getEmpWorkModeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active WorkingMode not found")));
        }

        if (basicInfo.getJoinTypeId() != null) {
            employee.setJoin_type_id(joiningAsRepository.findByIdAndIsActive(basicInfo.getJoinTypeId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active JoiningAs not found")));

            // Handle replacement logic
            if (basicInfo.getJoinTypeId() == 3) {
                if (basicInfo.getReplacedByEmpId() == null || basicInfo.getReplacedByEmpId() <= 0) {
                    throw new ResourceNotFoundException(
                            "replacedByEmpId is required when joinTypeId is 3 (Replacement). Please provide a valid replacement employee ID.");
                }

                employee.setEmployee_replaceby_id(employeeRepository.findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0)
                        .orElseThrow(() -> new ResourceNotFoundException(
                                "Inactive Replacement Employee not found with ID: " + basicInfo.getReplacedByEmpId() +
                                        ". Only inactive employees (is_active = 0) can be used as replacement.")));
            } else if (basicInfo.getReplacedByEmpId() != null && basicInfo.getReplacedByEmpId() > 0) {
                employee.setEmployee_replaceby_id(employeeRepository.findByIdAndIs_active(basicInfo.getReplacedByEmpId(), 0)
                        .orElse(null));
            } else {
                employee.setEmployee_replaceby_id(null);
            }

            // Handle contract dates
            if (basicInfo.getJoinTypeId() == 4) {
                if (basicInfo.getContractStartDate() != null) {
                    employee.setContract_start_date(basicInfo.getContractStartDate());
                } else if (basicInfo.getDateOfJoin() != null) {
                    employee.setContract_start_date(basicInfo.getDateOfJoin());
                }

                if (basicInfo.getContractEndDate() != null) {
                    employee.setContract_end_date(basicInfo.getContractEndDate());
                } else {
                    java.sql.Date startDate = basicInfo.getContractStartDate() != null ?
                            basicInfo.getContractStartDate() : basicInfo.getDateOfJoin();
                    if (startDate != null) {
                        long oneYearInMillis = 365L * 24 * 60 * 60 * 1000;
                        java.util.Date endDateUtil = new java.util.Date(startDate.getTime() + oneYearInMillis);
                        employee.setContract_end_date(new java.sql.Date(endDateUtil.getTime()));
                    }
                }
            }
        }

        if (basicInfo.getModeOfHiringId() != null) {
            employee.setModeOfHiring_id(modeOfHiringRepository.findByIdAndIsActive(basicInfo.getModeOfHiringId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active ModeOfHiring not found")));
        }

        // Update reference employees - treat 0 as null (optional fields)
        if (basicInfo.getReferenceEmpId() != null && basicInfo.getReferenceEmpId() > 0) {
            employee.setEmployee_reference(employeeRepository.findByIdAndIs_active(basicInfo.getReferenceEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reference Employee not found with ID: " + basicInfo.getReferenceEmpId())));
        } else {
            employee.setEmployee_reference(null);
        }

        if (basicInfo.getHiredByEmpId() != null && basicInfo.getHiredByEmpId() > 0) {
            employee.setEmployee_hired(employeeRepository.findByIdAndIs_active(basicInfo.getHiredByEmpId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Hired By Employee not found with ID: " + basicInfo.getHiredByEmpId())));
        } else {
            employee.setEmployee_hired(null);
        }

        if (basicInfo.getManagerId() != null && basicInfo.getManagerId() > 0) {
            employee.setEmployee_manager_id(employeeRepository.findByIdAndIs_active(basicInfo.getManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Manager not found with ID: " + basicInfo.getManagerId())));
        } else {
            employee.setEmployee_manager_id(null);
        }

        if (basicInfo.getReportingManagerId() != null && basicInfo.getReportingManagerId() > 0) {
            employee.setEmployee_reporting_id(employeeRepository.findByIdAndIs_active(basicInfo.getReportingManagerId(), 1)
                    .orElseThrow(() -> new ResourceNotFoundException("Active Reporting Manager not found with ID: " + basicInfo.getReportingManagerId())));
        } else {
            employee.setEmployee_reporting_id(null);
        }

        // Note: qualification_id will be set later from qualification tab's highest qualification
        // Status update is handled in onboardEmployee method (Back to Campus -> Pending at DO)

        logger.info("✅ Completed updating employee entity (emp_id: {})", employee.getEmp_id());
    }

    /**
     * Update EmpDetails fields from source to target
     * Helper method to copy all fields when updating existing record
     */
    public void updateEmpDetailsFields(EmpDetails target, EmpDetails source) {
        target.setAdhaar_name(source.getAdhaar_name());
        target.setDate_of_birth(source.getDate_of_birth());
        target.setPersonal_email(source.getPersonal_email());
        target.setEmergency_ph_no(source.getEmergency_ph_no());
        target.setRelation_id(source.getRelation_id());
        target.setAdhaar_no(source.getAdhaar_no());
        target.setPancard_no(source.getPancard_no());
        target.setAdhaar_enrolment_no(source.getAdhaar_enrolment_no());
        target.setBloodGroup_id(source.getBloodGroup_id());
        target.setCaste_id(source.getCaste_id());
        target.setReligion_id(source.getReligion_id());
        target.setMarital_status_id(source.getMarital_status_id());
        target.setIs_active(source.getIs_active());
        target.setStatus(source.getStatus());
    }

    /**
     * Update EmpDetails fields except personal_email (preserve existing email)
     * Used when email already exists in database to avoid unique constraint violation
     */
    public void updateEmpDetailsFieldsExceptEmail(EmpDetails target, EmpDetails source) {
        target.setAdhaar_name(source.getAdhaar_name());
        target.setDate_of_birth(source.getDate_of_birth());
        // DO NOT update personal_email - preserve existing email to avoid unique constraint violation
        // target.setPersonal_email(source.getPersonal_email()); // SKIPPED
        target.setEmergency_ph_no(source.getEmergency_ph_no());
        target.setRelation_id(source.getRelation_id());
        target.setAdhaar_no(source.getAdhaar_no());
        target.setPancard_no(source.getPancard_no());
        target.setAdhaar_enrolment_no(source.getAdhaar_enrolment_no());
        target.setBloodGroup_id(source.getBloodGroup_id());
        target.setCaste_id(source.getCaste_id());
        target.setReligion_id(source.getReligion_id());
        target.setMarital_status_id(source.getMarital_status_id());
        target.setIs_active(source.getIs_active());
        target.setStatus(source.getStatus());
    }

    /**
     * Save Agreement Information and Cheque Details
     * Agreement info (agreement_org_id, agreement_type, provided_cheque) is stored in Employee table
     * Cheque details are stored in EmpChequeDetails table (only if provided_cheque = true)
     */
    public void saveAgreementInfo(AgreementInfoDTO agreementInfo, Employee employee) {
        if (agreementInfo == null) return;

        // Set agreement information in Employee entity
        if (agreementInfo.getAgreementOrgId() != null) {
            employee.setAgreement_org_id(agreementInfo.getAgreementOrgId());
        }

        if (agreementInfo.getAgreementType() != null && !agreementInfo.getAgreementType().trim().isEmpty()) {
            employee.setAgreement_type(agreementInfo.getAgreementType());
        }

        // Set is_check_submit from frontend (passed directly from checkbox, not derived from providedCheque)
        // Store in Employee.is_check_submit field (OIS Check Submit)
        // Value: 1 = checked, 0 = unchecked, null = not provided (keeps existing value)
        if (agreementInfo.getIsCheckSubmit() != null) {
            employee.setIs_check_submit(agreementInfo.getIsCheckSubmit());
            logger.info("Updated is_check_submit (OIS Check Submit) for employee (emp_id: {}): {}",
                    employee.getEmp_id(), agreementInfo.getIsCheckSubmit());
        } else {
            logger.debug("is_check_submit not provided in AgreementInfoDTO, keeping existing value for employee (emp_id: {})",
                    employee.getEmp_id());
        }

        // Save cheque details only if provided_cheque is true
        // Supports multiple cheques - each cheque in the list creates or updates a separate EmpChequeDetails record
        if (Boolean.TRUE.equals(agreementInfo.getProvidedCheque())
                && agreementInfo.getChequeDetails() != null
                && !agreementInfo.getChequeDetails().isEmpty()) {

            int empId = employee.getEmp_id();

            // Get existing active cheque details for this employee
            List<EmpChequeDetails> existingCheques = empChequeDetailsRepository.findAll().stream()
                    .filter(c -> c.getEmpId() != null && c.getEmpId().getEmp_id() == empId && c.getIsActive() == 1)
                    .collect(Collectors.toList());

            // Process new cheques - update existing or create new
            for (int i = 0; i < agreementInfo.getChequeDetails().size(); i++) {
                AgreementInfoDTO.ChequeDetailDTO chequeDTO = agreementInfo.getChequeDetails().get(i);
                if (chequeDTO == null) continue;

                if (chequeDTO.getChequeNo() == null) {
                    throw new ResourceNotFoundException("Cheque Number is required (NOT NULL column)");
                }

                if (chequeDTO.getChequeBankName() == null || chequeDTO.getChequeBankName().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Cheque Bank Name is required (NOT NULL column)");
                }

                if (chequeDTO.getChequeBankIfscCode() == null || chequeDTO.getChequeBankIfscCode().trim().isEmpty()) {
                    throw new ResourceNotFoundException("Cheque Bank IFSC Code is required (NOT NULL column)");
                }

                if (i < existingCheques.size()) {
                    // Update existing record
                    EmpChequeDetails existing = existingCheques.get(i);
                    existing.setChequeNo(chequeDTO.getChequeNo());
                    existing.setChequeBankName(chequeDTO.getChequeBankName().trim());
                    existing.setChequeBankIfscCode(chequeDTO.getChequeBankIfscCode().trim());
                    existing.setIsActive(1);
                    existing.setUpdatedDate(new java.sql.Timestamp(System.currentTimeMillis()));
                    empChequeDetailsRepository.save(existing);
                    logger.debug("Updated existing EmpChequeDetails[{}] for employee (emp_id: {})", i, empId);
                } else {
                    // Create new record
                    EmpChequeDetails cheque = new EmpChequeDetails();
                    cheque.setEmpId(employee);
                    cheque.setChequeNo(chequeDTO.getChequeNo());
                    cheque.setChequeBankName(chequeDTO.getChequeBankName().trim());
                    cheque.setChequeBankIfscCode(chequeDTO.getChequeBankIfscCode().trim());
                    cheque.setIsActive(1);

                    // Set audit fields
                    if (employee.getCreated_by() != null) {
                        cheque.setCreatedBy(employee.getCreated_by());
                    } else {
                        cheque.setCreatedBy(1);
                    }
                    cheque.setCreatedDate(new java.sql.Timestamp(System.currentTimeMillis()));

                    empChequeDetailsRepository.save(cheque);
                    logger.debug("Created new EmpChequeDetails[{}] for employee (emp_id: {})", i, empId);
                }
            }

            // Mark any extra existing cheques as inactive
            if (existingCheques.size() > agreementInfo.getChequeDetails().size()) {
                for (int i = agreementInfo.getChequeDetails().size(); i < existingCheques.size(); i++) {
                    existingCheques.get(i).setIsActive(0);
                    existingCheques.get(i).setUpdatedDate(new java.sql.Timestamp(System.currentTimeMillis()));
                    empChequeDetailsRepository.save(existingCheques.get(i));
                    logger.debug("Marked EmpChequeDetails[{}] as inactive for employee (emp_id: {})", i, empId);
                }
            }

            logger.info("✅ Updated/Created {} cheque details for Employee ID: {}",
                    agreementInfo.getChequeDetails().size(), employee.getEmp_id());
        } else {
            // If provided_cheque is false or null, mark all existing cheques as inactive
            int empId = employee.getEmp_id();

            List<EmpChequeDetails> existingCheques = empChequeDetailsRepository.findAll().stream()
                    .filter(c -> c.getEmpId() != null && c.getEmpId().getEmp_id() == empId && c.getIsActive() == 1)
                    .collect(Collectors.toList());

            for (EmpChequeDetails existing : existingCheques) {
                existing.setIsActive(0);
                existing.setUpdatedDate(new java.sql.Timestamp(System.currentTimeMillis()));
                empChequeDetailsRepository.save(existing);
            }

            if (!existingCheques.isEmpty()) {
                logger.info("Marked {} existing cheque details as inactive (providedCheque=false) for Employee ID: {}",
                        existingCheques.size(), empId);
            }
        }
    }
}

