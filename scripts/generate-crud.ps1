# Gera CRUD no padrao do projeto (GenericController / GenericService).
# Uso (na raiz do repo, pasta que contem pom.xml):
#   .\scripts\generate-crud.ps1 -Entidade Marca -Campos "nome:String,paisOrigem:String"
#   .\scripts\generate-crud.ps1 -Entidade ItemPedido -Campos "quantidade:Integer,valorUnitario:Double" -Path "/item-pedido"
#   .\scripts\generate-crud.ps1 -Entidade Categoria -Campos "nome:String" -NoDtoId
#
# Tipos: String, Long, Integer, Double, Boolean, BigDecimal

param(
    [Parameter(Mandatory = $true)]
    [string] $Entidade,

    [Parameter(Mandatory = $true)]
    [string] $Campos,

    [string] $Path = $null,

    [switch] $NoDtoId,

    [switch] $Overwrite
)

$ErrorActionPreference = "Stop"

$AllowedTypes = @("String", "Long", "Integer", "Double", "Boolean", "BigDecimal")

function Get-KebabCase([string] $name) {
    return [regex]::Replace($name, '(?<!^)(?=[A-Z])', '-').ToLower()
}

function Get-SnakeCase([string] $name) {
    return [regex]::Replace($name, '(?<!^)(?=[A-Z])', '_').ToLower()
}

function Get-JavaBeanName([string] $field) {
    if ([string]::IsNullOrEmpty($field)) { return $field }
    return $field.Substring(0, 1).ToUpper() + $field.Substring(1)
}

function Parse-Fields([string] $spec) {
    $list = New-Object System.Collections.Generic.List[object]
    foreach ($part in $spec.Split(",")) {
        $p = $part.Trim()
        if ($p.Length -eq 0) { continue }
        $idx = $p.IndexOf(":")
        if ($idx -lt 0) { throw "Campo invalido (use nome:Tipo): '$p'" }
        $fname = $p.Substring(0, $idx).Trim()
        $ftype = $p.Substring($idx + 1).Trim()
        if ($fname -notmatch '^[a-z][a-zA-Z0-9]*$') { throw "Nome de campo invalido: '$fname'" }
        if ($AllowedTypes -notcontains $ftype) {
            throw "Tipo nao suportado '$ftype'. Use: $($AllowedTypes -join ', ')"
        }
        $list.Add([pscustomobject]@{ Name = $fname; Type = $ftype })
    }
    return $list
}

function Get-EntitySource([string] $className, [string] $table, $fields) {
    $extraImports = New-Object System.Collections.Generic.List[string]
    foreach ($f in $fields) {
        if ($f.Type -eq "BigDecimal") { $extraImports.Add("import java.math.BigDecimal;") }
    }
    $importBlock = ""
    if ($extraImports.Count -gt 0) {
        $importBlock = "`n" + (($extraImports | Sort-Object -Unique) -join "`n")
    }

    $bodyFields = ($fields | ForEach-Object { "private $($_.Type) $($_.Name);" }) -join "`n`t"
    $getters = ($fields | ForEach-Object {
        $n = $_.Name; $t = $_.Type; $bn = Get-JavaBeanName $n
        @"
	public $t get$bn() {
		return $n;
	}

	public void set$bn($t $n) {
		this.$n = $n;
	}
"@
    }) -join "`n`n`t"

    return @"
package com.api.rest.entidade;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;$importBlock

@Entity
@Table(name = "$table")
public class $className {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	$bodyFields

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	$getters

}
"@
}

function Get-DtoSource([string] $className, $fields, [bool] $includeId) {
    $extraImports = New-Object System.Collections.Generic.List[string]
    foreach ($f in $fields) {
        if ($f.Type -eq "BigDecimal") { $extraImports.Add("import java.math.BigDecimal;") }
    }
    $importBlock = ""
    if ($extraImports.Count -gt 0) {
        $importBlock = (($extraImports | Sort-Object -Unique) -join "`n") + "`n"
    }

    $idField = if ($includeId) { "private Long id;`n`t" } else { "" }
    $bodyFields = ($fields | ForEach-Object { "private $($_.Type) $($_.Name);" }) -join "`n`t"

    $idAccessor = ""
    if ($includeId) {
        $idAccessor = @"

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

"@
    }

    $getters = ($fields | ForEach-Object {
        $n = $_.Name; $t = $_.Type; $bn = Get-JavaBeanName $n
        @"
	public $t get$bn() {
		return $n;
	}

	public void set$bn($t $n) {
		this.$n = $n;
	}
"@
    }) -join "`n`n`t"

    return @"
package com.api.rest.entidade.dto;

import java.io.Serializable;
$importBlock
public class ${className}DTO implements Serializable {

	private static final long serialVersionUID = 1L;

	$idField$bodyFields
$idAccessor	$getters

}
"@
}

function Get-RepositorySource([string] $className) {
    return @"
package com.api.rest.repository;

import org.springframework.stereotype.Repository;

import com.api.rest.entidade.$className;
import com.crud.framework.repository.GenericRepository;

@Repository
public interface ${className}Repository extends GenericRepository<$className, Long> {}
"@
}

function Get-ServiceSource([string] $className) {
    return @"
package com.api.rest.service;

import com.api.rest.entidade.$className;
import com.crud.framework.service.GenericService;

public interface ${className}Service extends GenericService<$className, Long> {
}
"@
}

function Get-ServiceImplSource([string] $className) {
    return @"
package com.api.rest.service.impl;

import org.springframework.stereotype.Service;

import com.api.rest.entidade.$className;
import com.api.rest.repository.${className}Repository;
import com.api.rest.service.${className}Service;
import com.crud.framework.service.impl.GenericServiceImpl;


@Service
public class ${className}ServiceImpl extends GenericServiceImpl<$className, Long> implements ${className}Service {

	public ${className}ServiceImpl(${className}Repository repository) {
		super(repository);
	}

}
"@
}

function Get-ControllerSource([string] $className, [string] $mapping) {
    return @"
package com.api.rest.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.api.rest.entidade.$className;
import com.api.rest.entidade.dto.${className}DTO;
import com.crud.framework.config.GenericMapper;
import com.crud.framework.controller.GenericController;
import com.crud.framework.service.GenericService;


@RestController
@RequestMapping("$mapping")
public class ${className}Controller extends GenericController<$className, ${className}DTO, Long> {

	public ${className}Controller(GenericService<$className, Long> service, GenericMapper mapper) {
		super(service, mapper, $className.class, ${className}DTO.class);
	}
}
"@
}

function Write-TextFile([string] $filePath, [string] $text) {
    $dir = Split-Path -Parent $filePath
    if (-not (Test-Path $dir)) {
        New-Item -ItemType Directory -Path $dir -Force | Out-Null
    }
    $utf8NoBom = New-Object System.Text.UTF8Encoding $false
    [System.IO.File]::WriteAllText($filePath, $text, $utf8NoBom)
}

# --- main ---

$Entidade = $Entidade.Trim()
if ($Entidade -notmatch '^[A-Z][a-zA-Z0-9]*$') {
    Write-Error "Nome da entidade deve ser PascalCase (ex.: Produto)."
    exit 1
}

try {
    $fields = Parse-Fields $Campos
}
catch {
    Write-Error $_.Exception.Message
    exit 1
}

$scriptDir = Split-Path -Parent $MyInvocation.MyCommand.Path
$repoRoot = Split-Path -Parent $scriptDir
$javaBase = Join-Path $repoRoot "use-api-framework\src\main\java\com\api\rest"

$mapping = if ($Path) { $Path.Trim() } else { "/" + (Get-KebabCase $Entidade) }
if (-not $mapping.StartsWith("/")) {
    $mapping = "/" + $mapping
}

$table = "tbl_" + (Get-SnakeCase $Entidade)
$includeDtoId = -not $NoDtoId

$plan = @(
    @{ Rel = "entidade\$Entidade.java"; Content = (Get-EntitySource $Entidade $table $fields) },
    @{ Rel = "entidade\dto\${Entidade}DTO.java"; Content = (Get-DtoSource $Entidade $fields $includeDtoId) },
    @{ Rel = "repository\${Entidade}Repository.java"; Content = (Get-RepositorySource $Entidade) },
    @{ Rel = "service\${Entidade}Service.java"; Content = (Get-ServiceSource $Entidade) },
    @{ Rel = "service\impl\${Entidade}ServiceImpl.java"; Content = (Get-ServiceImplSource $Entidade) },
    @{ Rel = "controller\${Entidade}Controller.java"; Content = (Get-ControllerSource $Entidade $mapping) }
)

foreach ($item in $plan) {
    $full = Join-Path $javaBase $item.Rel
    if ((Test-Path $full) -and -not $Overwrite) {
        Write-Error "Ja existe (use -Overwrite): $($item.Rel)"
        exit 1
    }
    Write-TextFile $full $item.Content
    Write-Host "OK $($item.Rel)"
}

Write-Host ""
Write-Host "RequestMapping: $mapping"
Write-Host "Depois: mvn -pl use-api-framework -am compile"
