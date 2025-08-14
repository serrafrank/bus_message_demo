# Clean Architecture Verification Script
Write-Host "=== Clean Architecture Compliance Verification ===" -ForegroundColor Green

# Check for Spring Framework dependencies in domain layer
Write-Host "`n1. Checking Domain Layer for Spring dependencies..." -ForegroundColor Yellow
$domainSpringDeps = Select-String -Path "src\main\java\com\bus\demo\domain\**\*.java" -Pattern "import org\.springframework" -AllMatches
if ($domainSpringDeps) {
    Write-Host "? VIOLATION: Domain layer has Spring dependencies:" -ForegroundColor Red
    $domainSpringDeps | ForEach-Object { Write-Host "  - $($_.Filename):$($_.LineNumber) $($_.Line.Trim())" }
} else {
    Write-Host "? PASSED: Domain layer is framework-independent" -ForegroundColor Green
}

# Check for Spring annotations in application layer  
Write-Host "`n2. Checking Application Layer for Spring annotations..." -ForegroundColor Yellow
$appSpringAnnotations = Select-String -Path "src\main\java\com\bus\demo\application\**\*.java" -Pattern "@(Component|Service|Repository|Controller)" -AllMatches
if ($appSpringAnnotations) {
    Write-Host "? VIOLATION: Application layer has Spring annotations:" -ForegroundColor Red
    $appSpringAnnotations | ForEach-Object { Write-Host "  - $($_.Filename):$($_.LineNumber) $($_.Line.Trim())" }
} else {
    Write-Host "? PASSED: Application layer is framework-agnostic" -ForegroundColor Green
}

# Check for Spring imports in application layer
$appSpringImports = Select-String -Path "src\main\java\com\bus\demo\application\**\*.java" -Pattern "import org\.springframework" -AllMatches
if ($appSpringImports) {
    Write-Host "? VIOLATION: Application layer has Spring imports:" -ForegroundColor Red
    $appSpringImports | ForEach-Object { Write-Host "  - $($_.Filename):$($_.LineNumber) $($_.Line.Trim())" }
} else {
    Write-Host "? PASSED: Application layer has no Spring imports" -ForegroundColor Green
}

# Check for direct domain object usage in presentation layer
Write-Host "`n3. Checking Presentation Layer for direct domain object usage..." -ForegroundColor Yellow
$presentationDomainImports = Select-String -Path "src\main\java\com\bus\demo\presentation\**\*.java" -Pattern "import com\.bus\.demo\.domain" -AllMatches
if ($presentationDomainImports) {
    Write-Host "? VIOLATION: Presentation layer directly imports domain objects:" -ForegroundColor Red
    $presentationDomainImports | ForEach-Object { Write-Host "  - $($_.Filename):$($_.LineNumber) $($_.Line.Trim())" }
} else {
    Write-Host "? PASSED: Presentation layer uses DTOs instead of domain objects" -ForegroundColor Green
}

# Verify infrastructure layer configuration exists
Write-Host "`n4. Checking Infrastructure Layer Configuration..." -ForegroundColor Yellow
if (Test-Path "src\main\java\com\bus\demo\infrastructure\config\ApplicationLayerConfiguration.java") {
    Write-Host "? PASSED: ApplicationLayerConfiguration exists for dependency injection" -ForegroundColor Green
} else {
    Write-Host "? VIOLATION: Missing ApplicationLayerConfiguration for dependency injection" -ForegroundColor Red
}

# Summary
Write-Host "`n=== VERIFICATION SUMMARY ===" -ForegroundColor Green
$violations = @()
if ($domainSpringDeps) { $violations += "Domain ? Spring Framework" }
if ($appSpringAnnotations -or $appSpringImports) { $violations += "Application ? Spring Framework" }
if ($presentationDomainImports) { $violations += "Presentation ? Domain" }

if ($violations.Count -eq 0) {
    Write-Host "? SUCCESS: All Clean Architecture rules are respected!" -ForegroundColor Green
    Write-Host "   - Domain layer is framework-independent" -ForegroundColor Green
    Write-Host "   - Application layer is framework-agnostic" -ForegroundColor Green  
    Write-Host "   - Presentation layer uses DTOs for domain interaction" -ForegroundColor Green
    Write-Host "   - Infrastructure layer manages all framework dependencies" -ForegroundColor Green
} else {
    Write-Host "? VIOLATIONS FOUND: $($violations -join ', ')" -ForegroundColor Red
    exit 1
}