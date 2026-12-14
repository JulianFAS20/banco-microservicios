Feature: Cuentas, movimientos y reporte de estado de cuenta

  Background:
    * url karate.properties['baseUrl']
    * def clienteId = 'karate-jlema'
    * def numero = '7' + java.lang.String.valueOf(java.lang.System.nanoTime()).substring(8)
    * def hoy = java.time.LocalDate.now().toString()

  Scenario: Crear cuenta, registrar movimientos, validar saldo no disponible y generar reporte
    Given path 'cuentas'
    And request { numeroCuenta: '#(numero)', tipoCuenta: 'CORRIENTE', saldoInicial: 1000, estado: true, clienteId: '#(clienteId)' }
    When method post
    Then status 201
    And match response == { numeroCuenta: '#(numero)', tipoCuenta: 'CORRIENTE', saldoInicial: 1000, saldoDisponible: 1000, estado: true, clienteId: '#(clienteId)' }

    Given path 'cuentas', numero
    And request { estado: true }
    When method patch
    Then status 200

    Given path 'movimientos'
    And request { numeroCuenta: '#(numero)', valor: -575 }
    When method post
    Then status 201
    And match response.tipoMovimiento == 'RETIRO'
    And match response.saldo == 425
    * def idMovimiento = response.id

    Given path 'movimientos'
    And request { numeroCuenta: '#(numero)', valor: -1000 }
    When method post
    Then status 422
    And match response.detail == 'Saldo no disponible'

    Given path 'movimientos', idMovimiento
    And request { valor: -500 }
    When method put
    Then status 200
    And match response.saldo == 500

    Given path 'cuentas', numero
    When method get
    Then status 200
    And match response.saldoDisponible == 500

    Given path 'reportes'
    And param fecha = hoy + ',' + hoy
    And param cliente = clienteId
    When method get
    Then status 200
    And match response.cliente == 'Jose Lema'
    * def cuenta = karate.filter(response.cuentas, function(c){ return c.numeroCuenta == numero })[0]
    And match cuenta.saldoDisponible == 500
    And match cuenta.movimientos[0] contains { numeroCuenta: '#(numero)', tipo: 'CORRIENTE', saldoInicial: 1000, estado: true, movimiento: -500, saldoDisponible: 500 }

  Scenario: Parametros invalidos del reporte devuelven 400
    Given path 'reportes'
    And param fecha = '2022-02-10'
    And param cliente = clienteId
    When method get
    Then status 400
