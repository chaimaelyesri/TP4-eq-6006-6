import { describe, it, expect, vi, beforeEach } from 'vitest'
import { flushPromises, mount } from '@vue/test-utils'
import axios from 'axios'
import CabinsView from '../CabinsView.vue'

vi.mock('axios')

const CABINS_URL = '/cruises/JUPITER_MOONS_EXPLORATION_2085/cabins'

const ANY_CABINS = [
  { cabinId: 'A1', bookingId: 'booking-1', category: 'STANDARD' },
  { cabinId: 'K1', bookingId: 'booking-2', category: 'DELUXE' },
  { cabinId: 'A2', bookingId: 'booking-3', category: 'STANDARD' },
]

const mockGetCabins = (cabins: unknown[]) => {
  vi.mocked(axios.get).mockResolvedValue({ data: { cabins } })
}

const fetchCabins = async (wrapper: ReturnType<typeof mount>) => {
  await wrapper.find('[data-cy="fetch-cabin-attribution"]').trigger('click')
  await flushPromises()
}

describe('CabinsView', () => {
  beforeEach(() => {
    vi.resetAllMocks()
    vi.spyOn(console, 'log').mockImplementation(() => {})
    vi.spyOn(console, 'error').mockImplementation(() => {})
  })

  it('does not display a table before cabins are fetched', () => {
    const wrapper = mount(CabinsView)

    expect(wrapper.find('table').exists()).toBe(false)
  })

  it('requests cabin attributions with bookingDateTime criteria by default', async () => {
    mockGetCabins([])
    const wrapper = mount(CabinsView)

    await fetchCabins(wrapper)

    expect(axios.get).toHaveBeenCalledWith(CABINS_URL, { params: { criteria: 'bookingDateTime' } })
  })

  it('requests cabin attributions with the selected criteria', async () => {
    mockGetCabins([])
    const wrapper = mount(CabinsView)

    await wrapper.find('#criteria').setValue('travelers')
    await fetchCabins(wrapper)

    expect(axios.get).toHaveBeenCalledWith(CABINS_URL, { params: { criteria: 'travelers' } })
  })

  it('displays the cabins in a table in the order received', async () => {
    mockGetCabins(ANY_CABINS)
    const wrapper = mount(CabinsView)

    await fetchCabins(wrapper)

    expect(wrapper.find('table').exists()).toBe(true)
    const rows = wrapper.findAll('[data-cy="cabin-attribution-details"]')
    expect(rows).toHaveLength(ANY_CABINS.length)
    rows.forEach((row, index) => {
      expect(row.find('.cabin-id-item').text()).toBe(ANY_CABINS[index].cabinId)
      expect(row.find('.cabin-category-item').text()).toBe(ANY_CABINS[index].category)
      expect(row.find('.cabin-bookingId-item').text()).toBe(ANY_CABINS[index].bookingId)
    })
  })

  it('does not display a table when no cabin is attributed', async () => {
    mockGetCabins([])
    const wrapper = mount(CabinsView)

    await fetchCabins(wrapper)

    expect(wrapper.find('table').exists()).toBe(false)
  })

  it('hides the previous table when the request fails', async () => {
    mockGetCabins(ANY_CABINS)
    const wrapper = mount(CabinsView)
    await fetchCabins(wrapper)

    vi.mocked(axios.get).mockRejectedValue(new Error('Request failed'))
    await fetchCabins(wrapper)

    expect(wrapper.find('table').exists()).toBe(false)
  })
})
